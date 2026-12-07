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
 * 画面の出し分け用。操作の可否は、各エンドポイントが認可 API に問い合わせて判定する
 * @param canCreateTask タスクの登録（POST /bff/tasks）を許可されていれば true
 * @param canChangePassword パスワードの変更（PUT /bff/me/password）を許可されていれば true
 */
data class Capabilities(

    @param:JsonProperty("canCreateTask", required = true)
    @get:JsonProperty("canCreateTask", required = true) val canCreateTask: kotlin.Boolean,

    @param:JsonProperty("canChangePassword", required = true)
    @get:JsonProperty("canChangePassword", required = true) val canChangePassword: kotlin.Boolean
) {

}

