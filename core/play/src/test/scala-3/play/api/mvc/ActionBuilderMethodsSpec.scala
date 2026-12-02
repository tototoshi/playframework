/*
 * Copyright (C) from 2022 The Play Framework Contributors <https://github.com/playframework>, 2011-2021 Lightbend Inc. <https://www.lightbend.com>
 */

package play.api.mvc

import scala.concurrent.duration.*
import scala.concurrent.Await
import scala.concurrent.Future

import org.specs2.mutable.Specification
import play.api.http.HttpConfiguration
import play.api.libs.typedmap.TypedMap
import play.api.mvc.request.DefaultRequestFactory
import play.api.mvc.request.RemoteConnection
import play.api.mvc.request.RequestTarget

class ActionBuilderMethodsSpec extends Specification {
  private val Action = ActionBuilder.ignoringBody

  private def uriOf(using request: Request[?]): String = request.uri

  // The actions report what they saw via a header rather than the body, since reading
  // an HttpEntity requires a Materializer, which isn't available in this module's tests.
  private def uriHeader(result: Future[Result]): String =
    Await.result(result, 5.seconds).header.headers.getOrElse("X-Uri", "")

  private def dummyRequest[A](body: A): Request[A] =
    new DefaultRequestFactory(HttpConfiguration()).createRequest(
      connection = RemoteConnection("", false, None),
      method = "GET",
      target = RequestTarget("/hello", "/hello", Map.empty),
      version = "",
      headers = Headers(),
      attrs = TypedMap.empty,
      body = body,
    )

  "ActionBuilder context-function methods" should {
    "handle with default body parser" in {
      val action = Action.handle {
        Results.Ok.withHeaders("X-Uri" -> uriOf)
      }
      uriHeader(action(dummyRequest(AnyContentAsEmpty: AnyContent))) must_== "/hello"
    }

    "handle with a body parser" in {
      val action = Action(BodyParsers.utils.ignore("ignored")).handle {
        Results.Ok.withHeaders("X-Uri" -> (uriOf + summon[Request[String]].body))
      }
      uriHeader(action(dummyRequest("body"))) must_== "/hellobody"
    }

    "handleAsync with default body parser" in {
      val action = Action.handleAsync {
        Future.successful(Results.Ok.withHeaders("X-Uri" -> uriOf))
      }
      uriHeader(action(dummyRequest(AnyContentAsEmpty: AnyContent))) must_== "/hello"
    }

    "handleAsync with a body parser" in {
      val action = Action(BodyParsers.utils.ignore("ignored")).handleAsync {
        Future.successful(Results.Ok.withHeaders("X-Uri" -> (uriOf + summon[Request[String]].body)))
      }
      uriHeader(action(dummyRequest("body"))) must_== "/hellobody"
    }

    "use the body parser given to the builder" in {
      val parser = BodyParsers.utils.ignore("ignored")
      Action(parser).handle(Results.Ok).parser must be(parser)
    }
  }
}
