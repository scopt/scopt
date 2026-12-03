package scopttest

import scala.collection.mutable.ListBuffer
import scopt.OEffect.ReportError
import scopt.OParser

object Issue300 extends verify.BasicTestSuite {
  test("configuration checks run only on the selected command chain") {
    val seen = ListBuffer.empty[String]
    val builder = OParser.builder[String]
    import builder._

    def check(name: String) = checkConfig { config =>
      seen += name
      if (config == name) failure(name) else success
    }

    val parser = OParser.sequence(
      check("root"),
      cmd("left").children(
        check("left"),
        cmd("nested").children(check("nested"))
      ),
      cmd("right").children(check("right"))
    )

    def checkRun(
        args: List[String],
        fail: String,
        expectedChecks: List[String],
        errors: List[String] = Nil
    ): Unit = {
      seen.clear()
      val (result, effects) = OParser.runParser(parser, args, fail)
      assert(seen.toList.sorted == expectedChecks.sorted)
      assert(effects.collect { case ReportError(message) => message } == errors)
      assert(result == (if (errors.isEmpty) Some(fail) else None))
    }

    checkRun(Nil, "left", List("root"))
    checkRun(List("left"), "right", List("root", "left"))
    checkRun(List("left", "nested"), "right", List("root", "left", "nested"))
    checkRun(List("right"), "nested", List("root", "right"))
    checkRun(List("right"), "right", List("root", "right"), List("right"))
    checkRun(List("left", "nested"), "root", List("root", "left", "nested"), List("root"))
  }

  test("object-oriented parsers ignore configuration checks of other commands") {
    val parser = new scopt.OptionParser[Boolean]("scopt") {
      cmd("without-options")
      cmd("with-options").children(
        opt[Unit]("enabled").action((_, _) => true),
        checkConfig(config => if (config) success else failure("--enabled is required"))
      )
    }
    assert(parser.parse(List("without-options"), false).contains(false))
    assert(parser.parse(List("with-options", "--enabled"), false).contains(true))
  }
}
