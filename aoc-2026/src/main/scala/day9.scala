import cats.effect.*
import cats.syntax.all.*

import scala.annotation.tailrec
import scala.io.Source

object Day9 extends IOApp {

  type Board = Vector[Vector[Cell]]
  type Cell = '#' | '.' | '|' | '-' | 'F' | '7' | 'L' | 'J'
  type Blocked = Option[Boolean]

  final case class Adj(u: Cell, d: Cell, l: Cell, r: Cell)
  final case class AdjBlocked(u: Blocked, d: Blocked, l: Blocked, r: Blocked)

  def part1(lines: List[String]): Long = {
    val board = parse(lines)
//    board.foreach(row => println(row.mkString))
//    println()
    val resolved = traceTraces(board)
//    resolved.foreach(row => println(row.mkString))
    val time = cost(resolved)
    time
  }

  def part2(lines: List[String]): Long = 0

  def parse(lines: List[String]): Board = lines.toVector.map(_.toCharArray.toVector.map(toCell))

  def toCell(c: Char): Cell = c match {
    case '#' => '#'
    case '.' => '.'
    case '|' => '|'
    case '-' => '-'
    case 'F' => 'F'
    case '7' => '7'
    case 'L' => 'L'
    case 'J' => 'J'
    case _   => throw new IllegalArgumentException
  }

  @tailrec
  def traceTraces(b: Board): Board = findTraceableTraces(b) match {
    case None            => b
    case Some((x, y), c) => traceTraces(b.updated(x, b(x).updated(y, c)))
  }

  def findTraceableTraces(b: Board): Option[((Int, Int), Cell)] = b.zipWithIndex.collectFirstSome { (r, row) =>
    r.zipWithIndex.collectFirstSome { (cell, col) =>
      if (cell != '.') None
      else
        blocked(adjacent(b, row, col)) match {
          case AdjBlocked(Some(true), _, Some(true), _)   => Some((row, col), 'F')
          case AdjBlocked(Some(true), _, _, Some(true))   => Some((row, col), '7')
          case AdjBlocked(_, Some(true), Some(true), _)   => Some((row, col), 'L')
          case AdjBlocked(_, Some(true), _, Some(true))   => Some((row, col), 'J')
          case AdjBlocked(Some(true), Some(true), _, _)   => Some((row, col), '-')
          case AdjBlocked(_, _, Some(true), Some(true))   => Some((row, col), '|')
          case AdjBlocked(Some(false), _, Some(false), _) => Some((row, col), 'J')
          case AdjBlocked(Some(false), _, _, Some(false)) => Some((row, col), 'L')
          case AdjBlocked(_, Some(false), Some(false), _) => Some((row, col), '7')
          case AdjBlocked(_, Some(false), _, Some(false)) => Some((row, col), 'F')
          case AdjBlocked(Some(false), Some(false), _, _) => Some((row, col), '|')
          case AdjBlocked(_, _, Some(false), Some(false)) => Some((row, col), '-')
          case _                                          => None
        }
    }
  }

  def adjacent(b: Board, x: Int, y: Int): Adj = Adj(
    if (x == 0) '#' else b(x - 1)(y),
    if (x == b.length - 1) '#' else b(x + 1)(y),
    if (y == 0) '#' else b(x)(y - 1),
    if (y == b.head.length - 1) '#' else b(x)(y + 1)
  )

  def blocked(a: Adj): AdjBlocked = AdjBlocked(
    a.u match {
      case '.'                     => None
      case c if "#-LJ".contains(c) => Some(true)
      case _                       => Some(false)
    },
    a.d match {
      case '.'                     => None
      case c if "#-F7".contains(c) => Some(true)
      case _                       => Some(false)
    },
    a.l match {
      case '.'                     => None
      case c if "#|7J".contains(c) => Some(true)
      case _                       => Some(false)
    },
    a.r match {
      case '.'                     => None
      case c if "#|FL".contains(c) => Some(true)
      case _                       => Some(false)
    }
  )

  def cost(b: Board): Long =
    b.zipWithIndex.flatMap { (r, row) =>
      r.zipWithIndex.map { (cell, col) =>
        (1 + row + (col * 1000L)) * (cell match {
          case '|' => 2L
          case '-' => 3L
          case 'F' => 5L
          case '7' => 7L
          case 'L' => 11L
          case 'J' => 13L
          case '#' => 0
          case '.' => 0
        })
      }
    }.sum

  override def run(args: List[String]): IO[ExitCode] =
    IO(Source.fromResource("input9.txt"))
      .bracket { src =>
        val lines = src.getLines.toList
        IO.println(part1(lines)) >> IO.println(part2(lines))
      }(src => IO(src.close))
      .as(ExitCode.Success)
}
