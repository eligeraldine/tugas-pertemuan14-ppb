package com.example.news.data.repository

import com.example.news.data.api.RetrofitInstance
import com.example.news.data.model.Article

class NewsRepository {

    suspend fun getTopHeadlines(): List<Article> {
        return RetrofitInstance.api.getTopHeadlines().articles
    }


    suspend fun searchNews(query: String): List<Article> {
        return RetrofitInstance.api.searchNews(query).articles
    }
}