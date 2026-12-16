import cats.effect.*

import scala.annotation.tailrec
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
    val (seed, i, len) = parse(lines)
    val idx = i.toLong + 100000000000000L
    (idx until idx + len).map(reducePosition(seed)).mkString
  }

  @tailrec
  def reducePosition(seed: String)(idx: Long): Char = idx match {
    case n if n <= seed.length => seed.charAt((n - 1).toInt)
    case n if n > seed.length  => reducePosition(seed)(previous(n, seed.length))
  }

  def previous(n: Long, m: Int): Long =
    if (n <= m)
      n
    else {
      val round = math.ceil((math.sqrt(8.0 * (n - m) + 1) - 1) / 2).toLong
      val baseIdx = (round * (round - 1) / 2) + m + 1
      round + (round - (n - baseIdx)) - 1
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
