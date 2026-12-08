import cats.effect.*

import scala.collection.mutable
import scala.io.Source

object Day7 extends IOApp {

  sealed trait Instruction

  final case class At(x: Int, y: Int) extends Instruction
  final case class From(id: String, deltaX: Int, deltaY: Int) extends Instruction
  final case class Between(id1: String, id2: String) extends Instruction
  final case class UnBetween(center: String, otherEnd: String) extends Instruction

  def instrNum(i: Instruction): Int = i match {
    case At(_, _)        => 0
    case From(_, _, _)   => 1
    case Between(_, _)   => 2
    case UnBetween(_, _) => 3
  }

  def part1(lines: List[String]): (Int, Int) =
    coords("SHOVEL", parseInstructions(lines))

  def coords(id: String, instrs: Map[String, Instruction]): (Int, Int) =
    instrs(id) match {
      case At(x, y) => (x, y)
      case From(other, dx, dy) =>
        val base = coords(other, instrs)
        (base._1 + dx, base._2 + dy)
      case Between(other1, other2) =>
        val (base1, base2) = (coords(other1, instrs), coords(other2, instrs))
        ((base1._1 + base2._1) / 2, (base1._2 + base2._2) / 2)
      case UnBetween(c, other) =>
        val (center, end) = (coords(c, instrs), coords(other, instrs))
        (2 * center._1 - end._1, 2 * center._2 - end._2)
    }

  def parseInstructions(lines: List[String]): Map[String, Instruction] =
    lines.map { line =>
      line.split(' ').toList match {
        case List(id, _, "at", coords) =>
          val (x, y) = parseCoords(coords)
          id -> At(x, y)
        case List(id, _, coords, "from", other) =>
          val (x, y) = parseCoords(coords)
          id -> From(other, x, y)
        case List(id, _, "between", other1, _, other2) =>
          id -> Between(other1, other2)
      }
    }.toMap

  def part2(lines: List[String]): (Int, Int) = {
    val instructions = parseInstructionsFancy(lines).groupMap(_._1)(_._2).collect {
      case (id, hd :: Nil) => id -> hd
      case (id, instrs)    => id -> instrs.minBy(instrNum)
    }
    val ids = importantIds("X", instructions)
    coordsFancy(ids, instructions)("X")
  }

  def importantIds(id: String, instrs: Map[String, Instruction]): List[String] = {
    val ids = mutable.Queue.empty[String]
    val next = mutable.Queue(id)
    while (next.nonEmpty) {
      val curr = next.dequeue
      ids.enqueue(curr)
      instrs(curr) match {
        case At(_, _) => ()
        case From(other, _, _) =>
          if (!ids.contains(other) && !next.contains(other)) next.enqueue(other)
        case Between(other1, other2) =>
          if (!ids.contains(other1) && !next.contains(other1)) next.enqueue(other1)
          if (!ids.contains(other2) && !next.contains(other2)) next.enqueue(other2)
        case UnBetween(c, other) =>
          if (!ids.contains(c) && !next.contains(c)) next.enqueue(c)
          if (!ids.contains(other) && !next.contains(other)) next.enqueue(other)
      }
    }
    ids.toList.reverse
  }

  def coordsFancy(ids: List[String], instrs: Map[String, Instruction]): Map[String, (Int, Int)] = {
    def coordsFancyLoop(m: mutable.Map[String, (Int, Int)], instrs: Map[String, Instruction])(id: String): (Int, Int) =
      instrs(id) match {
        case At(x, y) =>
          val res = (x, y)
          m.update(id, res)
          res
        case From(other, dx, dy) =>
          val base = m(other)
          val res = (base._1 + dx, base._2 + dy)
          m.update(id, res)
          res
        case Between(other1, other2) =>
          val (base1, base2) = (m(other1), m(other2))
          val res = ((base1._1 + base2._1) / 2, (base1._2 + base2._2) / 2)
          m.update(id, res)
          res
        case UnBetween(c, other) =>
          val (center, end) = (m(c), m(other))
          val res = (2 * center._1 - end._1, 2 * center._2 - end._2)
          m.update(id, res)
          res
      }

    val coordMap = mutable.Map.empty[String, (Int, Int)]
    ids.map(coordsFancyLoop(coordMap, instrs))
    coordMap.toMap
  }

  def parseInstructionsFancy(lines: List[String]): List[(String, Instruction)] =
    lines.flatMap { line =>
      line.split(' ').toList match {
        case List(id, _, "at", coords) =>
          val (x, y) = parseCoords(coords)
          List(id -> At(x, y))
        case List(id, _, coords, "from", other) =>
          val (x, y) = parseCoords(coords)
          List(id -> From(other, x, y), other -> From(id, -x, -y))
        case List(id, _, "between", other1, _, other2) =>
          List(id -> Between(other1, other2), other1 -> UnBetween(id, other2), other2 -> UnBetween(id, other1))
      }
    }

  def parseCoords(coords: String): (Int, Int) = {
    val splitCoords = coords.split(",")
    (splitCoords.head.toInt, splitCoords.last.toInt)
  }

  override def run(args: List[String]): IO[ExitCode] =
    IO(Source.fromResource("input7.txt"))
      .bracket { src =>
        val lines = src.getLines.toList
        IO.println(part1(lines)) >> IO.println(part2(lines))
      }(src => IO(src.close))
      .as(ExitCode.Success)
}
