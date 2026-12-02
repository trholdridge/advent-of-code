import cats.effect.*

import scala.annotation.tailrec
import scala.io.Source

object Day2 extends IOApp {

  def part1(line: String): Int =
    line.foldLeft(0)((i, c) => i + distance(i % 6)(c))

  def part2(line: String): Int = {

    @tailrec
    def sortMoves(soFar: List[Char], currentOffset: Int, moves: List[Char]): List[Char] =
      moves match {
        case Nil => soFar
        case ms =>
          val (best, notBest) = ms.partition(_ == ms.maxBy(distance(currentOffset)))
          sortMoves(soFar ++ best, offset(best.head), notBest)
      }

    part1(sortMoves(Nil, 0, line.toList).mkString)
  }

  private def distance(o: Int)(c: Char): Int =
    if (o < offset(c)) offset(c) - o else 6 - o + offset(c)

  private def offset(c: Char): Int = c match {
    case 'r' => 0
    case 'o' => 1
    case 'y' => 2
    case 'g' => 3
    case 'b' => 4
    case 'v' => 5
  }

  override def run(args: List[String]): IO[ExitCode] =
    for {
      result <- IO(Source.fromResource("input2.txt")).bracket(src => IO(part2(src.getLines.next)))(src => IO(src.close))
      _ <- IO.println(result)
    } yield ExitCode.Success
}
