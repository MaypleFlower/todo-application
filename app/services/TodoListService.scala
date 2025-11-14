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

package services

import com.google.inject.Inject
import models.TodoItem
import models.result.{CreateTodoItemResult, GetAllTodoItemsResult, GetTodoItemResult}
import repositories.TodoListRepository

import java.util.UUID
import scala.concurrent.{ExecutionContext, Future}

class TodoListService @Inject() (
    repository: TodoListRepository
  )(
    implicit ec:          ExecutionContext) {

  def getItem(id: UUID): Future[GetTodoItemResult] = repository.getItem(id).map(GetTodoItemResult(_))

  def getAllItems: Future[GetAllTodoItemsResult] = repository.getAll.map(GetAllTodoItemsResult(_))

  def createItem(item: TodoItem): Future[CreateTodoItemResult] = {
    repository.upsert(item).map(CreateTodoItemResult(_))
  }

  def updateItem(item: TodoItem): Future[Unit] =
    repository.upsert(item).map(_ => ())

  def deleteAll(): Future[Boolean] = repository.deleteAll()

  def deleteItem(id: UUID): Future[Boolean] = repository.delete(id)

}
