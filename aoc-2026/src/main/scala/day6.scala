import cats.effect.*

import scala.collection.mutable
import scala.io.Source

object Day6 extends IOApp {

  final case class Coord(x: Int, y: Int)
  type Grid = Map[Int, List[Int]]
  type DistMap = Map[Int, Int]

  def part1(lines: List[String]): Int = {
    val grid: Grid = parseGrid(lines)
    val dists: DistMap = populateDists(grid)
    grid.keys.maxBy(distanceFromTwoEdges(grid, dists))
  }

  def part2(lines: List[String]): List[(Int, Int)] = {
    val grid: Grid = parseGrid(lines)
    val dists: DistMap = populateDists(grid)
    val coords = mutable.Map(1 -> Coord(47, 30), 2 -> Coord(29, 59), 3 -> Coord(56, 35))
    println(dists(1))
    println(grid(1).map(dists))
    println(grid(1).map(adj => adj -> grid(adj)))
    println(dists(2))
    println(grid(2).map(dists))
    println(dists(3))
    println(grid(3).map(dists))
    List((-1, -1))
  }

  def distanceFromTwoEdges(grid: Grid, d: DistMap)(id: Int): Int = grid(id) match {
    case fst :: snd :: Nil                => 0
    case three @ fst :: snd :: thd :: Nil => 1 + three.map(id => d(id)).min
    case four                             => 2 + four.map(id => d(id)).sorted.take(2).sum
  }

  def parseGrid(lines: List[String]): Grid = {
    val adjGrid: mutable.Map[Int, List[Int]] = mutable.Map.empty
    lines.foreach { line =>
      val ids = line.split("[-,]")
      val hd = ids.head.toInt
      val tl = ids.tail.toList.map(_.toInt)
      adjGrid.update(hd, tl ++ adjGrid.getOrElse(hd, Nil))
      tl.foreach { id =>
        adjGrid.update(id, hd +: adjGrid.getOrElse(id, Nil))
      }
    }
    adjGrid.toMap
  }

  def populateDists(grid: Grid): DistMap = {
    val dists = mutable.Map.empty[Int, Int]
    val toAdd = mutable.Queue.from(grid.keys.filter(grid(_).length < 4))
    while (toAdd.nonEmpty) {
      val curr = toAdd.removeHead()
      toAdd.addAll(grid(curr).filterNot(id => dists.contains(id) || toAdd.contains(id)))
      dists.update(curr, grid(curr) match {
        case adj if adj.length < 4 => 0
        case four                  => 1 + four.map(id => dists.get(id)).collect { case Some(d) => d }.min
      })
    }
    dists.toMap
  }

  override def run(args: List[String]): IO[ExitCode] =
    IO(Source.fromResource("input6.txt"))
      .bracket { src =>
        val lines = src.getLines.toList
        IO.println(part1(lines)) >> IO.println(part2(lines))
      }(src => IO(src.close))
      .as(ExitCode.Success)
}
