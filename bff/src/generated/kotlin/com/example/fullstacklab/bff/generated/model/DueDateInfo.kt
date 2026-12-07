package com.example.fullstacklab.bff.generated.model

import java.util.Objects
import com.fasterxml.jackson.annotation.JsonProperty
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
 * タスクの期限日の補足情報（営業日かどうかと祝日の名前）。外部サービス（カレンダー API）から取得した内容を返す
 * @param date 対象の日付（タスクの期限日）
 * @param businessDay 営業日かどうか。営業日なら true、営業日でなければ false
 * @param holidayName 祝日の名前。祝日でなければ null
 */
data class DueDateInfo(

    @field:Valid
    @param:JsonProperty("date", required = true)
    @get:JsonProperty("date", required = true) val date: java.time.LocalDate,

    @param:JsonProperty("businessDay", required = true)
    @get:JsonProperty("businessDay", required = true) val businessDay: kotlin.Boolean,

    @param:JsonProperty("holidayName")
    @get:JsonProperty("holidayName") val holidayName: kotlin.String? = null
) {

}

