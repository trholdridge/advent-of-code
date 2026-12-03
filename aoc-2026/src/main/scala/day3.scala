import cats.effect.*

import scala.io.Source

object Day3 extends IOApp {

  type Grid = Vector[Vector[Boolean]]

  val part1: List[String] => Int = doIt(countSquares)

  val part2: List[String] => Int = doIt(countNonsense)

  private def doIt(f: Grid => Int => Int)(lines: List[String]): Int = {
    val grid = lines.toVector.map(_.toVector.map(_ == '#'))
    (1 to math.min(grid.length, grid.head.length)).map(f(grid)).sum
  }

  private def countSquares(grid: Grid)(n: Int): Int = {
    val indices = for {
      row <- 0 until grid.length - n
      col <- 0 until grid.head.length - n
    } yield (row, col)
    indices.count {
      case (row, col) =>
        grid(row)(col) && grid(row + n)(col) && grid(row)(col + n) && grid(row + n)(col + n)
    }
  }

  private def countNonsense(grid: Grid)(n: Int): Int = {
    val indices = for {
      row <- 0 until grid.length - n
      col <- 0 until grid.head.length - n
      skew <- 0 until n
    } yield (row, col, skew)
    indices.count {
      case (row, col, skew) =>
        grid(row)(col + skew) && grid(row + n - skew)(col) && grid(row + skew)(col + n) && grid(row + n)(col + n - skew)
    }
  }

  override def run(args: List[String]): IO[ExitCode] =
    IO(Source.fromResource("input3.txt"))
      .bracket { src =>
        val lines = src.getLines.toList
        IO.println(part1(lines)) >> IO.println(part2(lines))
      }(src => IO(src.close))
      .as(ExitCode.Success)
}
