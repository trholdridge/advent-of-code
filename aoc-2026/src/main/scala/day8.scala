import cats.effect.*

import scala.io.Source

object Day8 extends IOApp {

  def part1(lines: List[String]): String = {
    val (seed, idx, len) = parse(lines)
    var round = 1
    var current = seed
    while (current.length < idx + len - 1) {
      current = current + current.substring(round - 1, round - 1 + round).reverse
      round = round + 1
    }
    current.substring(idx - 1, idx - 1 + len)
  }

  def part2(lines: List[String]): String = {
    val (seed, idx, len) = parse(lines)
    var round = 1
    var current = seed
//    while (current.length + round - 1 < idx + 100000000000000L + len - 1) {
//      current = current.substring(round - 1) + current.substring(0, round).reverse
//      round = round + 1
//    }
    current
  }

  def parse(lines: List[String]): (String, Int, Int) = {
    val items = lines.map(_.split(": ").last)
    (items.head, items.tail.head.toInt, items.tail.tail.head.toInt)
  }

  override def run(args: List[String]): IO[ExitCode] =
    IO(Source.fromResource("input8.txt"))
      .bracket { src =>
        val lines = src.getLines.toList
        IO.println(part1(lines)) >> IO.println(part2(lines))
      }(src => IO(src.close))
      .as(ExitCode.Success)
}
