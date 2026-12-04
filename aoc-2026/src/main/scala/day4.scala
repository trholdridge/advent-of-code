import cats.effect.*

import scala.annotation.tailrec
import scala.io.Source

object Day4 extends IOApp {

  def part1(lines: List[String]): Int =
    lines.map { line =>
      (1 to line.length)
        .find(n => compatible("", line.grouped(n).toList))
        .getOrElse(0)
    }.sum

  def part2(lines: List[String]): Int = {
    val code = lines.mkString
    (1 to code.length)
      .find(n => compatible("", code.grouped(n).toList))
      .getOrElse(0)
  }

  @tailrec
  private def compatible(code: String, codes: List[String]): Boolean = codes match {
    case Nil => !code.contains('x')
    case hd :: tl =>
      val i = intersect(code, hd)
      !i.contains('x') && compatible(i, tl)
  }

  private def intersect(s1: String, s2: String): String =
    s1.zipAll(s2, '?', '?')
      .map {
        case ('?', c)           => c
        case (c, '?')           => c
        case (c, c2) if c == c2 => c
        case _                  => 'x'
      }
      .mkString

  override def run(args: List[String]): IO[ExitCode] =
    IO(Source.fromResource("input4.txt"))
      .bracket { src =>
        val lines = src.getLines.toList
        IO.println(part1(lines)) >> IO.println(part2(lines))
      }(src => IO(src.close))
      .as(ExitCode.Success)
}
