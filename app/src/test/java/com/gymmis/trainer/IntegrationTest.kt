package com.gymmis.trainer

import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.Assert.*
import org.junit.Test

class IntegrationTest {
    @Test fun formLimits() {
        assertTrue(FormRules.name("  Arjun  "))
        assertFalse(FormRules.name("A"))
        assertFalse(FormRules.name("x".repeat(21)))
        assertTrue(FormRules.email("trainer@example.com"))
        assertFalse(FormRules.email("invalid"))
        assertTrue(FormRules.password("12345"))
        assertFalse(FormRules.password("1234"))
        assertFalse(FormRules.rate("0"))
        assertTrue(FormRules.rate("999999"))
        assertFalse(FormRules.rate("1000000"))
        assertFalse(FormRules.rate("1.5"))
        assertTrue(FormRules.gym("Iron House"))
        assertFalse(FormRules.gym(" "))
        assertFalse(FormRules.gym("x".repeat(121)))
    }

    @Test fun onboardingContract() = runBlocking {
        val server = MockWebServer()
        server.start()
        try {
            val api = ApiClient.create(server.url("/").toString())
            val profile = """{"specialties":[],"trainingDays":[],"startTimes":[],"sessionLength":null,"ratePerSession":null,"currency":"INR","gym":null}"""
            val metadata = """{"SPECIALTIES":["Strength"],"TRAINING_DAYS":["Mon"],"START_TIMES":[{"value":"06:00","label":"6:00 AM"}],"SESSION_LENGTHS":[45]}"""
            fun enqueue(payload: String, code: Int = 200) {
                server.enqueue(MockResponse().setResponseCode(code).setHeader("Content-Type", "application/json")
                    .setBody("""{"statusCode":$code,"message":"OK","payload":$payload}"""))
            }
            enqueue("""{"requestId":"request-1"}""", 201)
            val registered = api.register(RegisterRequest("Arjun", "a@example.com", "12345")).body()!!.payload!!
            assertEquals("request-1", registered.requestId)
            val register = server.takeRequest()
            assertEquals("/v1/gym/coach/register", register.path)
            assertTrue(register.body.readUtf8().contains("fullName"))

            enqueue("""{"token":"token","coachId":1,"isOnboardingDone":false,"onboarding":$profile,"metadata":$metadata}""")
            val verified = api.verify(VerifyRequest(registered.requestId, "123456")).body()!!.payload!!
            assertEquals("token", verified.token)
            assertEquals("/v1/gym/coach/verify-otp", server.takeRequest().path)

            enqueue("""{"isOnboardingDone":false,"onboarding":$profile,"metadata":$metadata}""")
            val resumed = api.metadata("Bearer token").body()!!.payload!!
            assertEquals("06:00", resumed.metadata.START_TIMES.single().value)
            val resume = server.takeRequest()
            assertEquals("GET", resume.method)
            assertEquals("/v1/gym/coach/onboarding/metadata", resume.path)
            assertEquals("Bearer token", resume.getHeader("Authorization"))

            enqueue("""{"coach":{"fullName":"Arjun","specialties":["Strength"],"trainingDays":["Mon"],"startTimes":["06:00"],"sessionLength":45,"ratePerSession":1500,"currency":"INR","gym":"Iron House"}}""")
            val saved = api.onboard("Bearer token", OnboardingRequest(listOf("Strength"), listOf("Mon"),
                listOf("06:00"), 45, 1500, "Iron House")).body()!!.payload!!
            assertEquals("Iron House", saved.coach.gym)
            val submit = server.takeRequest()
            assertEquals("/v1/gym/coach/onboarding", submit.path)
            assertEquals("Bearer token", submit.getHeader("Authorization"))
            assertTrue(submit.body.readUtf8().contains("06:00"))
        } finally { server.shutdown() }
    }
}
