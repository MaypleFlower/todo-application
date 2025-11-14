/*
 * Copyright 2025 HM Revenue & Customs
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

package models.api.response

import io.scalaland.chimney.dsl.into
import models.TodoItem
import models.result.CreateTodoItemResult
import play.api.http.Writeable
import play.api.libs.json.{Json, OFormat}

import java.util.UUID

case class CreateTodoItemResponse(id: UUID)

object CreateTodoItemResponse {
  implicit val writes: OFormat[CreateTodoItemResponse] = Json.format[CreateTodoItemResponse]
  implicit val writeable: Writeable[CreateTodoItemResponse] = Writeable.writeableOf_JsValue
    .map(Json.toJson[CreateTodoItemResponse])

  def fromResult(result: CreateTodoItemResult): CreateTodoItemResponse = result.into[CreateTodoItemResponse].transform
}

