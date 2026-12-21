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

package controllers.noticeOptions

import controllers.actions.*
import models.{AgentChangeNoticeOptions, CheckMode, Mode, NormalMode}
import pages.{AgentChangeNoticeOptionsPage, AgentNoticeOptionsPage}
import play.api.i18n.{I18nSupport, MessagesApi}
import play.api.mvc.{Action, AnyContent, MessagesControllerComponents}
import services.AgentNoticeOptionsService
import uk.gov.hmrc.play.bootstrap.frontend.controller.FrontendBaseController
import views.html.agent.AgentConfirmNoticeOptionsView

import javax.inject.Inject
import scala.concurrent.ExecutionContext

class AgentConfirmNoticeOptionsController @Inject()(
                                       override val messagesApi: MessagesApi,
                                       getData: DataRetrievalAction,
                                       requireData: DataRequiredAction,
                                       val controllerComponents: MessagesControllerComponents,
                                       view: AgentConfirmNoticeOptionsView,
                                       identify: AgentIdentifierAction,
                                       noticeOptionsService: AgentNoticeOptionsService
                                     ) (implicit ec: ExecutionContext) extends FrontendBaseController with I18nSupport {

  def onPageLoad(mode: Mode): Action[AnyContent] =
    (identify andThen getData andThen requireData) {
      implicit request =>

        (request.userAnswers.get(AgentNoticeOptionsPage),
          request.userAnswers.get(AgentChangeNoticeOptionsPage)) match {

          case (None, _) =>
            Redirect(controllers.noticeOptions.routes.AgentNoticeOptionsController.onPageLoad(NormalMode))

          case (Some(_), None) =>
            Redirect(controllers.noticeOptions.routes.AgentChangeNoticeOptionsController.onPageLoad(NormalMode))

          case (Some(_), Some(answers))
            if answers == AgentChangeNoticeOptions.defaultAnswers =>
            Redirect(controllers.noticeOptions.routes.AgentChangeNoticeOptionsController.onPageLoad(CheckMode))

          case (Some(_), Some(answers)) =>
            Ok(view(mode, request.enrolmentReference.value, Some(answers)))
        }
    }

  def onSubmit(): Action[AnyContent] =
    (identify andThen getData andThen requireData).async { implicit request =>
      noticeOptionsService
        .submitNoticeOptions(
          request.userAnswers,
          request.credentialId,
          request.enrolmentReference.value
        )
        .map { _ =>
          Redirect(controllers.noticeOptions.routes.AgentNoticeOptionsConfirmationController.onPageLoad())
        }
        .recover {
          case _ =>
            Redirect(controllers.noticeOptions.routes.AgentConfirmNoticeOptionsController.onPageLoad())
        }
    }
}
