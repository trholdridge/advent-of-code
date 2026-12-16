import cats.effect.*

import scala.collection.mutable
import scala.io.Source

object Day10 extends IOApp {

  sealed trait Tile
  case object Shelter extends Tile
  case object Path extends Tile
  case object Crystal extends Tile

  type Floor = Vector[Vector[Tile]]
  final case class Robot(x: Int, y: Int)
  final case class Region(f: Floor, rs: Vector[Robot])

  def part1(lines: List[String]): Long =
    makeRegions(lines).map(shortestTotal(_).toLong).product

  def part2(lines: List[String]): Long = 0

  def makeRegions(lines: List[String]): Vector[Region] =
    lines
      .foldLeft(Vector(Vector.empty)) { (soFar, line) =>
        if (line.isEmpty) soFar :+ Vector.empty
        else soFar.dropRight(1) :+ (soFar.last :+ line)
      }
      .map(makeRegion)

  def makeRegion(lines: Vector[String]): Region = lines.foldLeft(Region(Vector.empty, Vector.empty)) { (r, line) =>
    Region(
      r.f :+ line.toVector.map {
        case 'S'       => Shelter
        case '.' | '@' => Path
        case '#'       => Crystal
      },
      r.rs ++ line.toVector.zipWithIndex.filter(_._1 == '@').map((_, i) => Robot(r.f.length, i))
    )
  }

  def shortestTotal(r: Region): Int = r.rs.flatMap(shortest(r)).sum

  def shortest(r: Region)(bot: Robot): Option[Int] = {
    val q = mutable.Queue((bot.x, bot.y) -> 0)
    val visited = mutable.Set((bot.x, bot.y) -> 0)
    var shelter: Option[Int] = None
    while (shelter.isEmpty) {
      val ((x, y), steps) = q.dequeue()
      val adj = adjacent(r, x, y).filterNot(coord => visited.exists(other => coord == other._1)).map((_, steps + 1))
      q.enqueueAll(adj)
      visited.addAll(adj)
      if (r.f(x)(y) == Shelter) shelter = Some(steps)
    }
    shelter
  }

  def adjacent(r: Region, x: Int, y: Int): List[(Int, Int)] =
    List((x - 1, y), (x + 1, y), (x, y - 1), (x, y + 1)).filter {
      case (a, b) =>
        (a >= 0 && a < r.f.length && b >= 0 && b < r.f.head.length) && (r.f(a)(b) == Shelter || r.f(a)(b) == Path)
    }

  override def run(args: List[String]): IO[ExitCode] =
    IO(Source.fromResource("input10.txt"))
      .bracket { src =>
        val lines = src.getLines.toList
        IO.println(part1(lines)) >> IO.println(part2(lines))
      }(src => IO(src.close))
      .as(ExitCode.Success)
}
