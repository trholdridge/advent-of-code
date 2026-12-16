import cats.effect.*

import scala.io.Source

object Day11 extends IOApp {

  sealed trait Instruction

  final case class Plus(n: Long, cond: Option[Long => Boolean]) extends Instruction
  final case class Minus(n: Long, cond: Option[Long => Boolean]) extends Instruction

  def part1(lines: List[String]): Long = parse(lines).foldLeft(2026L) { (acc, i) =>
    i match {
      case Plus(n, c)  => if (c.forall(_.apply(acc))) acc + n else acc
      case Minus(n, c) => if (c.forall(_.apply(acc))) n - acc else acc
    }
  }

  def part2(lines: List[String]): Int =
    parse(lines).reverse
      .take(75)
      .foldLeft(Set(2026L)) { (locsSoFar, i) =>
        locsSoFar.flatMap { loc =>
          i match {
            case Plus(n, None)     => Set(loc - n)
            case Plus(n, Some(c))  => Set(loc).filterNot(c) ++ Set(loc - n).filter(c)
            case Minus(n, None)    => Set(n - loc)
            case Minus(n, Some(c)) => Set(loc).filterNot(c) ++ Set(n - loc).filter(c)
          }
        }
      }
      .size

  def parse(lines: List[String]): List[Instruction] = lines.map { line =>
    line.split(" ").toList.tail.tail match {
      case List(_, "+", n)               => Plus(n.toLong, None)
      case List(_, "+", n, _, _, ">", m) => Plus(n.toLong, Some(_ > m.toLong))
      case List(_, "+", n, _, _, "<", m) => Plus(n.toLong, Some(_ < m.toLong))
      case List(n, "-", _)               => Minus(n.toLong, None)
      case List(n, "-", _, _, _, ">", m) => Minus(n.toLong, Some(_ > m.toLong))
      case List(n, "-", _, _, _, "<", m) => Minus(n.toLong, Some(_ < m.toLong))
    }
  }

  override def run(args: List[String]): IO[ExitCode] =
    IO(Source.fromResource("test.txt"))
      .bracket { src =>
        val lines = src.getLines.toList
        IO.println(part1(lines)) >> IO.println(part2(lines))
      }(src => IO(src.close))
      .as(ExitCode.Success)
}
