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

package repositories

import com.google.inject.Inject
import models.TodoItem
import org.mongodb.scala.bson.BsonDocument
import org.mongodb.scala.model._
import uk.gov.hmrc.mongo.MongoComponent
import uk.gov.hmrc.mongo.play.json.PlayMongoRepository

import java.time.LocalDate
import java.util.UUID
import java.util.concurrent.TimeUnit
import javax.inject.Singleton
import scala.concurrent.{ExecutionContext, Future}

trait TodoListRepository {
  def getItem(id: UUID): Future[Option[TodoItem]]
  def getAll: Future[List[TodoItem]]
  def upsert(item: TodoItem): Future[UUID]
  def delete(id:   UUID):     Future[Boolean]
  def deleteAll(): Future[Boolean]
}

@Singleton
class TodoListRepositoryImpl @Inject() (mongoComponent: MongoComponent)(implicit ec: ExecutionContext)
    extends PlayMongoRepository[TodoItem](
      collectionName = "todo-items",
      mongoComponent = mongoComponent,
      domainFormat = TodoItem.format,
      indexes = Seq(
        IndexModel(
          Indexes.ascending("id"), //here is important
          IndexOptions()
            .name("id")
            .unique(true)
            .background(false)
            .expireAfter(5000, TimeUnit.SECONDS)
        )
      ),
      replaceIndexes = true
    )
    with TodoListRepository {

  def getItem(id: UUID): Future[Option[TodoItem]] =
    collection.find(Filters.equal("id", id.toString)).headOption()

  def getAll: Future[List[TodoItem]] = {
    collection.find(BsonDocument()).toFuture().map(_.toList)
  }

  def upsert(item: TodoItem): Future[UUID] = {
    val updates = Updates.combine(
      Updates.set("id", item.id.toString),
      Updates.set("task", item.task),
      Updates.set("description", item.description),
      Updates.set("dueDate", item.dueDate.map(_.toString).getOrElse(LocalDate.now().toString)),
      Updates.set("completed", item.completed)
    )

    collection
      .findOneAndUpdate(
        Filters.equal("id", item.id.toString),
        updates,
        FindOneAndUpdateOptions().upsert(true)
      )
      .toFuture()
      .map(_ => item.id)
  }

  def delete(id: UUID): Future[Boolean] =
    collection.deleteOne(Filters.equal("id", id.toString)).toFuture().map(_.wasAcknowledged)

  def deleteAll(): Future[Boolean] = collection.deleteMany(BsonDocument()).toFuture().map(_.wasAcknowledged())
}
