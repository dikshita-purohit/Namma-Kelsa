package com.example.mindmatrixnammakelsa.data.repository

import android.content.Context
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GeminiRepository @Inject constructor(
    private val context: Context
) {
    private val apiKey = "AIzaSyD5nsA5fJF-LTdTn_FG8HqRmgalJJCRNAA" // Replace with your actual API key
    
    suspend fun generateSearchQuery(userQuery: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            val generativeModel = GenerativeModel(
                modelName = "gemini-pro",
                apiKey = apiKey
            )
            
            val prompt = """
                You are helping a user find skilled workers for their needs. 
                The user said: "$userQuery"
                
                Extract the key skills or worker types they are looking for.
                Return only a comma-separated list of skills from this list:
                Plumber, Electrician, Carpenter, Painter, Mason, Cleaner, Gardener, Driver, Cook, Security Guard, Tailor, Mechanic
                
                If no specific skill is mentioned, return "All".
                Do not include any explanation, just the skills separated by commas.
            """.trimIndent()
            
            val response = generativeModel.generateContent(content {
                text(prompt)
            })
            
            val skills = response.text?.trim() ?: "All"
            Result.success(skills)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun generateWorkerRecommendation(
        taskDescription: String,
        workerSkills: List<String>
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val generativeModel = GenerativeModel(
                modelName = "gemini-pro",
                apiKey = apiKey
            )
            
            val prompt = """
                A user needs help with: "$taskDescription"
                A worker has these skills: ${workerSkills.joinToString(", ")}
                
                Rate how suitable this worker is for the task on a scale of 1-10.
                Provide a brief explanation (max 50 words).
                Format your response as: "Rating: X/10 - [explanation]"
            """.trimIndent()
            
            val response = generativeModel.generateContent(content {
                text(prompt)
            })
            
            val recommendation = response.text?.trim() ?: "Unable to generate recommendation"
            Result.success(recommendation)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
