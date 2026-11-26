package com.orbit.network

import android.app.Activity
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresExtension
import androidx.credentials.CreatePublicKeyCredentialRequest
import androidx.credentials.CreatePublicKeyCredentialResponse
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.GetPublicKeyCredentialOption
import androidx.credentials.PublicKeyCredential
import androidx.core.text.HtmlCompat
import com.google.gson.Gson
import com.orbit.dashboard.apod.model.picdayModel
import com.orbit.dashboard.base.App
import com.orbit.prelogin.auth.login.model.LoginStartRequest
import com.orbit.prelogin.auth.login.model.LoginVerifyRequest
import com.orbit.prelogin.auth.login.model.LoginVerifyResponse
import com.orbit.network.room_space.dao.ApodDao
import com.orbit.network.room_space.dao.EventDao
import com.orbit.network.room_space.dao.NeosDao
import com.orbit.network.room_space.dao.WeatherDeo
import com.orbit.network.room_space.entity.ApodEntity
import com.orbit.network.room_space.entity.EventEntity
import com.orbit.network.room_space.entity.NeosEntity
import com.orbit.network.room_space.entity.WeatherEntity
import com.orbit.other.Cons
import com.orbit.other.SharedPref
import retrofit2.HttpException
import com.orbit.other.helper.formatKilometers
import com.orbit.other.helper.formatMeters
import com.orbit.other.helper.toFormattedVelocity
import com.orbit.prelogin.auth.register.model.RegisterRequest
import com.orbit.prelogin.auth.register.model.RegisterVerifyRequest
import javax.inject.Inject

class Repository @Inject constructor(val spaceDao: ApodDao,
                                     val neosDao: NeosDao,
                                     val eventDao: EventDao,
                                     val weatherDao: WeatherDeo) {
    val apiSpace: RetrofitApi = RetrofitClient.getSpaceRetrofit().create(RetrofitApi::class.java)
    val apodSpace: RetrofitApi = RetrofitClient.getApodRetrofit().create(RetrofitApi::class.java)
    val apiSpace2: RetrofitApi = RetrofitClient.getSpaceRetrofit2().create(RetrofitApi::class.java)
    val apiAuth: RetrofitApi = RetrofitClient.getAuth().create(RetrofitApi::class.java)
    val spaceToken = App.sharedPref.getString(Cons.SPACE_TOKEN, Cons.spaceToken)
    @RequiresExtension(extension = Build.VERSION_CODES.S, version = 7)
    suspend fun syncSpaceData(start_date: String, end_date: String) {

        val response = apodSpace.getPicByDay(spaceToken, start_date, end_date)

        if (!response.isSuccessful) {
            throw HttpException(response)
            return
        }

        if (response.body() != null && response.body()?.size != 0) {
            response.body()?.forEach {
                spaceDao.insert(
                    ApodEntity(
                        date = it.date,
                        title = htmlToText(it.title),
                        explanation = cleanExplanation(it.explanation),
                        imageUrl = resolveImageUrl(it),
                        copyright = htmlToText(it.copyright ?: it.credit).ifBlank { null }
                    )
                )
            }
        }
    }

    private val imgSrcRegex = Regex("""<img[^>]+src\s*=\s*["']([^"']+)["']""", RegexOption.IGNORE_CASE)

    /** `url` is the article page in this feed, so pick a real image URL. */
    private fun resolveImageUrl(item: picdayModel): String {
        val hd = item.hdurl?.takeIf { it.isNotBlank() && !it.contains("cq5dam.thumbnail") }
        val htmlImg = item.basicHtml?.let { imgSrcRegex.find(it)?.groupValues?.get(1) }
        // hdurl is a resized still (also used for videos); fall back to the <IMG> in basic_html,
        // then to whatever hdurl we have (even a thumbnail beats nothing).
        return hd ?: htmlImg ?: item.hdurl ?: ""
    }

    /** Drops the "Explanation:" label and the trailing "Tomorrow's picture" teaser, then strips HTML. */
    private fun cleanExplanation(html: String?): String {
        if (html.isNullOrBlank()) return ""
        val body = html
            .replaceFirst(Regex("""^\s*<strong>\s*Explanation:\s*</strong>""", RegexOption.IGNORE_CASE), "")
            .replace(Regex("""(<br\s*/?>\s*)*<strong>\s*Tomorrow's picture:.*$""", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)), "")
        return htmlToText(body)
    }

    private fun htmlToText(html: String?): String {
        if (html.isNullOrBlank()) return ""
        return HtmlCompat.fromHtml(html, HtmlCompat.FROM_HTML_MODE_LEGACY)
            .toString()
            .replace(' ', ' ')
            .replace(Regex("[ \\t]+"), " ")
            .trim()
    }

    fun getSpaceData() = spaceDao.getAllApods()
    suspend fun getNeoByDays(today: String) {

        val response = apiSpace.getNeoByDay(spaceToken, today)

        if (!response.isSuccessful) {
            throw HttpException(response)
            return
        }
        if (response.isSuccessful && response.body() != null) {

            response.body()?.near_earth_objects?.forEach { (date, list) ->
                val dateTime = date

                list.forEach { neo ->

                    val Status = when {
                        neo.is_potentially_hazardous_asteroid -> "Hazardous"
                        neo.is_sentry_object -> "Sentry"
                        else -> ""
                    }
                    neosDao.insert(
                        NeosEntity(
                            date = dateTime,
                            title = neo.name,
                            status = Status,
                            distance = neo.close_approach_data.get(0).miss_distance.kilometers.formatKilometers(),
                            velocity = neo.close_approach_data.get(0).relative_velocity.kilometers_per_hour.toFormattedVelocity(),
                            diameter = "${
                                neo.estimated_diameter.kilometers.estimated_diameter_max.toString()
                                    .formatMeters()
                            } - ${
                                neo.estimated_diameter.kilometers.estimated_diameter_min.toString()
                                    .formatMeters()
                            } ",
                            approachDate = neo.close_approach_data.get(0).close_approach_date_full
                        )
                    )

                    println("${neo.name} on $date")
                }
            }
        }
    }

    fun getNeos() = neosDao.getAllNeos()
    suspend fun Events(days: String) {
        val response = apiSpace2.getEvents(days)

        if (!response.isSuccessful) {
            throw HttpException(response)
            return
        }

        if (response.isSuccessful && response.body() != null) {
            response.body()?.events?.forEach {

                eventDao.insert(
                    EventEntity(
                        id = it.id
                    )
                )
            }
        }
    }

    fun getEvents() = eventDao.getAllEvents()

    suspend fun weather() {
        val response = apiSpace.getWeather(spaceToken)

        if (!response.isSuccessful) {
            throw HttpException(response)
            return
        }

        if (response.isSuccessful && response.body() != null) {

            response.body()?.forEach { it ->
                Log.d("Iddddddddddddd", "${it.messageId}")

                weatherDao.insert(

                    WeatherEntity(
                        messageID = it.messageId,
                        messageType = it.messageType,
                        messageURL = it.messageUrl,
                        messageIssueTime = it.messageIssueTime,
                        messageBody = it.messageBody,
                    )
                )
            }
        } else {
            Log.d("Iddddddddddddd", "error")
        }
    }

    fun getWeather() = weatherDao.getAllWeather()

    suspend fun register(
        activity: Activity,
        request: RegisterRequest
    ): NetworkResult<LoginVerifyResponse> {

        val response = try {
            NetworkResult.Success(apiAuth.register(request))
        } catch (e: Exception) {
            e.printStackTrace()
            return NetworkResult.Error("Network error: ${e.message}")
        }

        try {
            val credentialManager = CredentialManager.create(activity)
            val publicKeyJson = Gson().toJsonTree(response.data?.publicKey).asJsonObject
            publicKeyJson.add(
                "authenticatorSelection", Gson().toJsonTree(
                    mapOf(
                        "authenticatorAttachment" to "platform",
                        "residentKey" to "required",
                        "requireResidentKey" to true,
                        "userVerification" to "required"
                    )
                )
            )
            val requestJsonString = publicKeyJson.toString()

            val createRequest = CreatePublicKeyCredentialRequest(
                requestJson = requestJsonString
            )

            val credentialResponse = credentialManager.createCredential(
                context = activity,
                request = createRequest
            ) as CreatePublicKeyCredentialResponse

            val verifyResponse = apiAuth.registerVirfy(
                RegisterVerifyRequest(
                    email = request.email,
                    credential = credentialResponse.registrationResponseJson
                )
            )
            if (!verifyResponse.isSuccessful || verifyResponse.body() == null) {
                return NetworkResult.Error("Registration failed")
            }

            return NetworkResult.Success(verifyResponse.body()!!)

        } catch (e: Exception) {
            e.printStackTrace()
            return NetworkResult.Error("Passkey creation failed: ${e.message}")
        }
    }

    suspend fun login(
        activity: Activity,
        email: String
    ): NetworkResult<LoginVerifyResponse> {

        val response = try {
            NetworkResult.Success(
                apiAuth.loginStart(
                    LoginStartRequest(email)
                )
            )
        } catch (e: Exception) {
            e.printStackTrace()
            return NetworkResult.Error("Network error: ${e.message}")
        }

        try {

            val credentialManager = CredentialManager.create(activity)

            val requestJson = Gson().toJson(response.data?.body()?.publicKey)

            val getRequest =
                GetCredentialRequest(
                    listOf(
                        GetPublicKeyCredentialOption(
                            requestJson
                        )
                    )
                )

            val credentialResult =
                credentialManager.getCredential(
                    context = activity,
                    request = getRequest
                )

            val publicKeyCredential =
                credentialResult.credential as PublicKeyCredential

            val verifyResponse =
                apiAuth.loginVerify(
                    LoginVerifyRequest(
                        email = email,
                        credential = publicKeyCredential.authenticationResponseJson
                    )
                )
            if (!verifyResponse.isSuccessful || verifyResponse.body() == null) {
                return NetworkResult.Error("Login failed")
            }

            return NetworkResult.Success(verifyResponse.body()!!)


        } catch (e: Exception) {

            e.printStackTrace()

            return NetworkResult.Error(
                "Passkey login failed: ${e.message}"
            )
        }
    }

    suspend fun deleteAccount(
        email: String,
    ): NetworkResult<LoginVerifyResponse> {

        return try {
            val map: Map<String, String> = mapOf(
                "email" to email
            )
            Log.d("sssdfsfssd","${map}")
            val response = apiAuth.deleteAccount(map)
            if (!response.isSuccessful || response.body() == null) {
                NetworkResult.Error("Account deletion failed")
            } else {
                NetworkResult.Success(response.body()!!)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            NetworkResult.Error("Network error: ${e.message}")
        }
    }

    }


