import cats.effect._
import scala.io.Source

object Day1 extends IOApp {

  def part1(lines: List[String]): Int =
    lines.distinct
      .sortBy(s => lines.count(_ == s))
      .reverse
      .take(3)
      .map(_.toInt)
      .product

  def part2(lines: List[String]): Int =
    lines.distinct
      .sortBy(s => lines.count(_ == s))
      .take(3)
      .map(_.toInt)
      .product

  override def run(args: List[String]): IO[ExitCode] =
    for {
      result <- IO(Source.fromResource("input1.txt")).bracket(src =>
        IO(part2(src.getLines().toList)))(src => IO(src.close()))
      _ <- IO.println(result)
    } yield ExitCode.Success
}
