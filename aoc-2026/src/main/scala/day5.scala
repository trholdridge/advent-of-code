import cats.effect.*

import scala.annotation.tailrec
import scala.collection.mutable
import scala.io.Source

object Day5 extends IOApp {

  sealed trait Button

  final case class Append(n: Int) extends Button
  final case class Multiply(n: Int) extends Button
  final case class Divide(n: Int) extends Button
  final case class Replace(a: Int, b: Int) extends Button
  case object Octal extends Button
  case object Backspace extends Button

  // This made sense when I wrote it
  def part1(lines: List[String]): Int =
    (1 to 3).scanLeft(Set(0))(possibleNums(parseButtons(lines))).reduce(_ ++ _).sum

  // I think this is the least cats effect scala I've ever produced
  def part2(lines: List[String]): Int = {
    val pushButtons: Int => Set[Int] = applyButtons(parseButtons(lines))
    val reachable: mutable.Set[Int] = mutable.Set.empty
    val toExplore: mutable.Queue[Int] = mutable.Queue(0)
    while (toExplore.nonEmpty) {
      val curr = toExplore.removeHead()
      val next = pushButtons(curr)
      toExplore.addAll(next -- reachable)
      reachable.addAll(next)
    }
    reachable.sum
  }

  def possibleNums(buttons: List[Button])(previousNums: Set[Int], num: Int): Set[Int] =
    previousNums.flatMap(applyButtons(buttons))

  def applyButtons(buttons: List[Button])(i: Int): Set[Int] =
    buttons.toSet.map(applyButton(_, i))

  def applyButton(b: Button, i: Int): Int = {
    val res = b match {
      case Append(n)     => (i.toString + n.toString).toInt
      case Multiply(n)   => i * n
      case Divide(n)     => i / n
      case Replace(a, b) => i.toString.replace(a.toString, b.toString).toInt
      case Octal         => i.toOctalString.toInt
      case Backspace     => i / 10
    }
    if (res < 10000) res else i
  }

  def parseButtons(lines: List[String]): List[Button] =
    lines.head.split(" ").toList.map(s => s.substring(1, s.length - 1)).map {
      case "oct"                => Octal
      case "bksp"               => Backspace
      case s if s.contains('*') => Multiply(s.substring(1).toInt)
      case s if s.contains('/') => Divide(s.substring(1).toInt)
      case s if s.contains("->") =>
        val nums = s.split("->")
        Replace(nums.head.toInt, nums.last.toInt)
      case s => Append(s.toInt)
    }

  override def run(args: List[String]): IO[ExitCode] =
    IO(Source.fromResource("input5.txt"))
      .bracket { src =>
        val lines = src.getLines.toList
        IO.println(part1(lines)) >> IO.println(part2(lines))
      }(src => IO(src.close))
      .as(ExitCode.Success)
}
