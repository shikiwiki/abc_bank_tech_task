package com.example.abc.data.repository

import android.content.Context
import com.example.abc.data.model.Attraction
import com.example.abc.data.model.Page
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

class MockDataProvider(
    private val context: Context
) : DataProvider {

    override suspend fun getAllPages(): List<Page> =
        withContext(Dispatchers.IO) {
            val jsonString = context.assets
                .open("data/cities.json")
                .bufferedReader()
                .use { it.readText() }

            val rootObject = JSONObject(jsonString)
            val pagesArray = rootObject.getJSONArray("pages")

            parsePages(pagesArray)
        }

    private fun parsePages(array: JSONArray): List<Page> {
        return buildList {
            for (i in 0 until array.length()) {
                val pageObject = array.getJSONObject(i)

                add(
                    Page(
                        id = pageObject.getInt("id"),
                        city = pageObject.getString("city"),
                        country = pageObject.getString("country"),
                        imageUrl = pageObject.getString("imageUrl"),
                        items = parseAttractions(
                            pageObject.getJSONArray("items")
                        )
                    )
                )
            }
        }
    }

    private fun parseAttractions(array: JSONArray): List<Attraction> {
        return buildList {
            for (i in 0 until array.length()) {
                val attractionObject = array.getJSONObject(i)

                add(
                    Attraction(
                        id = attractionObject.getString("id"),
                        title = attractionObject.getString("title"),
                        description = attractionObject.getString("description"),
                        category = attractionObject.getString("category"),
                        imageUrl = attractionObject.getString("imageUrl")
                    )
                )
            }
        }
    }
}