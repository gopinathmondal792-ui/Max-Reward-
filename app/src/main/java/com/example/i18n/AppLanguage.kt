package com.example.i18n

enum class AppLanguage(val code: String, val nativeName: String) {
  ENGLISH("en", "English"),
  BENGALI("bn", "বাংলা"),
  HINDI("hi", "हिन्दी");

  companion object {
    fun fromCode(code: String?): AppLanguage =
      entries.firstOrNull { it.code == code } ?: ENGLISH
  }
}
