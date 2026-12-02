/*
 * Copyright (C) from 2022 The Play Framework Contributors <https://github.com/playframework>, 2011-2021 Lightbend Inc. <https://www.lightbend.com>
 */

package play.api.mvc

import scala.concurrent.Future

trait ActionBuilderMethods[+R[_], B] { self: ActionBuilder[R, B] =>

  /**
   * Constructs an `Action` with default content, passing the request as a context parameter.
   *
   * For example:
   * {{{
   * val echo = Action.handle {
   *   Ok("Got request [" + summon[Request[?]] + "]")
   * }
   * }}}
   *
   * @param block the action code
   * @return an action
   */
  final def handle(block: R[B] ?=> Result): Action[B] =
    apply(request => block(using request))

  /**
   * Constructs an `Action` that returns a future of a result, with default content, passing the request as a
   * context parameter.
   *
   * For example:
   * {{{
   * val hello = Action.handleAsync {
   *   ws.url(summon[Request[?]].getQueryString("url").get).get().map { r =>
   *     if (r.status == 200) Ok("The website is up") else NotFound("The website is down")
   *   }
   * }
   * }}}
   *
   * @param block the action code
   * @return an action
   */
  final def handleAsync(block: R[B] ?=> Future[Result]): Action[B] =
    async(request => block(using request))
}
