/*
 * Copyright 2026 HM Revenue & Customs
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package controllers.atAGlance

import models.NormalMode
import controllers.actions.AgentIdentifierAction
import play.api.i18n.I18nSupport
import play.api.mvc.{Action, AnyContent, MessagesControllerComponents}
import uk.gov.hmrc.play.bootstrap.frontend.controller.FrontendBaseController
import views.html.agent.AgentPlaceholderView

import javax.inject.Inject

class AgentPlaceholderController @Inject()(
                                            val controllerComponents: MessagesControllerComponents,
                                            identify: AgentIdentifierAction,
                                            view: AgentPlaceholderView
                                          ) extends FrontendBaseController with I18nSupport {

  def downloadClients(): Action[AnyContent]   = page("agentPlaceholder.downloadClients", routes.AgentClientsController.onPageLoad().url)
  def filingChoices(): Action[AnyContent]     = page("agentPlaceholder.filingChoices", routes.AgentPlaceholderController.filingChoices().url)
  def noticeOptions(): Action[AnyContent]     = page("agentPlaceholder.noticeOptions", controllers.noticeOptions.routes.AgentNoticeOptionsController.onPageLoad(NormalMode).url)
  def notificationEmail(): Action[AnyContent] = page("agentPlaceholder.notificationEmail", routes.AgentPlaceholderController.notificationEmail().url)

  private def page(key: String, current: String): Action[AnyContent] = identify { implicit request =>
    Ok(view(key, request.enrolmentReference.value, current))
  }
}
