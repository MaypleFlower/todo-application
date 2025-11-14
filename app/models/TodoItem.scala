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

package models

import io.scalaland.chimney.dsl._
import models.api.request.{CreateTodoItemRequest, UpdateTodoItemRequest}
import play.api.libs.json.{Json, OFormat}
import services.UuidGenerator

import java.time.LocalDate
import java.util.UUID

case class TodoItem(
    id:          UUID,
    task:        String,
    description: String,
    dueDate:     Option[LocalDate],
    completed:   Boolean)

object TodoItem {

  def apply(request: CreateTodoItemRequest)(implicit uuidGeneratorService: UuidGenerator): TodoItem =
    request
      .into[TodoItem]
      .withFieldConst(_.id, uuidGeneratorService.generate)
      .withFieldConst(_.completed, false)
      .transform

  def apply(id: UUID, request: UpdateTodoItemRequest): TodoItem =
    request.into[TodoItem]
      .withFieldConst(_.id, id).transform

  implicit val format: OFormat[TodoItem] = Json.format[TodoItem]
}
