package com.example.fullstacklab.bff.generated.model

import java.util.Objects
import com.example.fullstacklab.bff.generated.model.DueDateInfo
import com.example.fullstacklab.bff.generated.model.DueDateInfoStatus
import com.fasterxml.jackson.annotation.JsonCreator
import com.fasterxml.jackson.annotation.JsonProperty
import com.fasterxml.jackson.annotation.JsonValue
import jakarta.validation.constraints.DecimalMax
import jakarta.validation.constraints.DecimalMin
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size
import jakarta.validation.Valid

/**
 * タスクの詳細。タスクの項目に、期限日の補足情報と canComplete を加えたもので、詳細取得と完了のレスポンスで返す
 * @param id タスクの ID
 * @param title タスクのタイトル
 * @param createdByName 登録者の名前
 * @param createdAt 登録日時
 * @param canComplete 「完了にする」ボタンの出し分け用で、未完了のタスクの完了を許可されていれば true（完了済みなら false）。操作の可否は、タスクの完了のエンドポイントが認可 API に問い合わせて判定する
 * @param dueDateInfoStatus 
 * @param description タスクの説明。説明が無ければ null
 * @param dueDate タスクの期限日。期限日が無ければ null
 * @param completedAt 完了日時。null なら未完了
 * @param dueDateInfo 期限日の補足情報。dueDateInfoStatus が AVAILABLE のときだけ値が入り、それ以外は null
 */
data class TaskDetailView(

    @param:JsonProperty("id", required = true)
    @get:JsonProperty("id", required = true) val id: kotlin.Long,

    @param:JsonProperty("title", required = true)
    @get:JsonProperty("title", required = true) val title: kotlin.String,

    @param:JsonProperty("createdByName", required = true)
    @get:JsonProperty("createdByName", required = true) val createdByName: kotlin.String,

    @param:JsonProperty("createdAt", required = true)
    @get:JsonProperty("createdAt", required = true) val createdAt: java.time.OffsetDateTime,

    @param:JsonProperty("canComplete", required = true)
    @get:JsonProperty("canComplete", required = true) val canComplete: kotlin.Boolean,

    @field:Valid
    @param:JsonProperty("dueDateInfoStatus", required = true)
    @get:JsonProperty("dueDateInfoStatus", required = true) val dueDateInfoStatus: DueDateInfoStatus,

    @param:JsonProperty("description")
    @get:JsonProperty("description") val description: kotlin.String? = null,

    @field:Valid
    @param:JsonProperty("dueDate")
    @get:JsonProperty("dueDate") val dueDate: java.time.LocalDate? = null,

    @param:JsonProperty("completedAt")
    @get:JsonProperty("completedAt") val completedAt: java.time.OffsetDateTime? = null,

    @field:Valid
    @param:JsonProperty("dueDateInfo")
    @get:JsonProperty("dueDateInfo") val dueDateInfo: DueDateInfo? = null
) {

}

