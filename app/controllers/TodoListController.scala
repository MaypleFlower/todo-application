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

package controllers

import com.google.inject.{Inject, Singleton}
import models.TodoItem
import models.api.request.{CreateTodoItemRequest, UpdateTodoItemRequest}
import models.api.response.{CreateTodoItemResponse, GetAllTodoItemsResponse, GetTodoItemResponse, UpdateTodoItemResponse}
import play.api.libs.json.{JsValue, Json}
import play.api.mvc.{Action, AnyContent, BaseController, ControllerComponents}
import services.{TodoListService, UuidGeneratorService}

import java.util.UUID
import scala.concurrent.ExecutionContext
import scala.language.postfixOps

@Singleton
class TodoListController @Inject() (
    val controllerComponents: ControllerComponents,
    todoListService:          TodoListService,
    uuidGeneratorService:     UuidGeneratorService
  )(
    implicit ec: ExecutionContext)
    extends BaseController {

  def getItem(id: UUID): Action[AnyContent] =
    Action.async { _ =>
      todoListService.getItem(id).map(result => Ok(GetTodoItemResponse.fromResult(result)))
    }

  def getAll: Action[AnyContent] =
    Action.async { _ =>
      todoListService.getAllItems.map(result => Ok(GetAllTodoItemsResponse.fromResult(result)))
    }

  def createItem(): Action[JsValue] =
    Action.async(parse.json) { request =>
      val item = TodoItem(request.body.as[CreateTodoItemRequest])(uuidGeneratorService)
      todoListService
        .createItem(item)
        .map(result => Ok(CreateTodoItemResponse.fromResult(result)))
    }

  def updateItem(id: UUID): Action[JsValue] =
    Action(parse.json).async { request =>
      val item = TodoItem(id, request.body.as[UpdateTodoItemRequest])
      todoListService
        .updateItem(item)
        .map(_ => Ok(UpdateTodoItemResponse(id)))
        .recover(_ => InternalServerError(Json.toJson("something failed")))
    }

  def deleteAll(): Action[AnyContent] =
    Action.async { _ =>
      todoListService.deleteAll().map(_ => NoContent)
    }

  def deleteItem(id: UUID): Action[AnyContent] =
    Action.async { _ =>
      todoListService.deleteItem(id).map(_ => NoContent)
    }
}
