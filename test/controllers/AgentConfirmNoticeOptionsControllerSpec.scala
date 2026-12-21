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

package controllers

import base.SpecBase
import controllers.actions.TestEnrolments.agentReference
import models.{AgentChangeNoticeOptions, AgentNoticeOptions, NormalMode}
import models.AgentChangeNoticeOptions.{byPost, noChange, online}
import pages.{AgentChangeNoticeOptionsPage, AgentNoticeOptionsPage}
import play.api.test.FakeRequest
import play.api.test.Helpers.*
import views.html.agent.AgentConfirmNoticeOptionsView
import play.api.test.CSRFTokenHelper.*

class AgentConfirmNoticeOptionsControllerSpec extends SpecBase {

  "Agent Confirm Notice Options Controller" - {

    "must return OK when all required answers exist and at least one option has changed" in {

      val changeAnswers = AgentChangeNoticeOptions(
        p6 = online,
        p6B = noChange,
        p9_p9B = byPost,
        sl1_sl2 = noChange
      )

      val userAnswers = emptyUserAnswers
        .set(AgentNoticeOptionsPage, Set(AgentNoticeOptions.Option1)).success.value
        .set(AgentChangeNoticeOptionsPage, changeAnswers).success.value

      val application = applicationBuilder(userAnswers = Some(userAnswers)).build()

      running(application) {
        val request = FakeRequest(GET, controllers.noticeOptions.routes.AgentConfirmNoticeOptionsController.onPageLoad().url
        ).withCSRFToken

        val result = route(application, request).value

        val view = application.injector.instanceOf[AgentConfirmNoticeOptionsView]

        status(result) mustEqual OK
        contentAsString(result) mustEqual view(NormalMode, agentReference, Some(changeAnswers))(request, messages(application)).toString
      }
    }

    "must redirect when the apply-to-all answer is missing" in {

      val userAnswers = emptyUserAnswers
        .set(AgentChangeNoticeOptionsPage, AgentChangeNoticeOptions(online, noChange, noChange, noChange)).success.value

      val application = applicationBuilder(userAnswers = Some(userAnswers)).build()

      running(application) {
        val request = FakeRequest(GET, controllers.noticeOptions.routes.AgentConfirmNoticeOptionsController.onPageLoad().url
        ).withCSRFToken

        val result = route(application, request).value

        status(result) mustEqual SEE_OTHER
        redirectLocation(result).value mustEqual
          controllers.noticeOptions.routes.AgentNoticeOptionsController.onPageLoad(NormalMode).url
      }
    }


    "must redirect when all notice options are set to no change" in {

      val userAnswers = emptyUserAnswers
        .set(AgentNoticeOptionsPage, Set(AgentNoticeOptions.Option1)).success.value
        .set(AgentChangeNoticeOptionsPage, AgentChangeNoticeOptions.defaultAnswers).success.value

      val application = applicationBuilder(userAnswers = Some(userAnswers)).build()

      running(application) {
        val request = FakeRequest(GET,controllers.noticeOptions.routes.AgentConfirmNoticeOptionsController.onPageLoad().url
        ).withCSRFToken

        val result = route(application, request).value

        status(result) mustEqual SEE_OTHER
        redirectLocation(result).value mustEqual
          controllers.noticeOptions.routes.AgentChangeNoticeOptionsController.onPageLoad(models.CheckMode).url
      }
    }
  }
}