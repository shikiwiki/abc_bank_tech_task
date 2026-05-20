package com.example.abc.data.repository

import com.example.abc.data.model.Page

interface DataProvider {
    suspend fun getAllPages(): List<Page>
}