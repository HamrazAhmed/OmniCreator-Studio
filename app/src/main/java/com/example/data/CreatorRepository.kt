package com.example.data

import com.example.data.dao.AiModelAccountDao
import com.example.data.dao.NicheProfileDao
import com.example.data.dao.ScriptProjectDao
import com.example.data.dao.SocialAccountDao
import com.example.data.entity.AiModelAccountEntity
import com.example.data.entity.NicheProfileEntity
import com.example.data.entity.ScriptProjectEntity
import com.example.data.entity.SocialAccountEntity
import kotlinx.coroutines.flow.Flow

class CreatorRepository(
    private val socialAccountDao: SocialAccountDao,
    private val aiModelAccountDao: AiModelAccountDao,
    private val scriptProjectDao: ScriptProjectDao,
    private val nicheProfileDao: NicheProfileDao
) {
    val allSocialAccounts: Flow<List<SocialAccountEntity>> = socialAccountDao.getAllAccounts()
    val allAiAccounts: Flow<List<AiModelAccountEntity>> = aiModelAccountDao.getAllAiAccounts()
    val allScripts: Flow<List<ScriptProjectEntity>> = scriptProjectDao.getAllScripts()
    val allNicheProfiles: Flow<List<NicheProfileEntity>> = nicheProfileDao.getAllNicheProfiles()

    // Niche Profiles CRUD
    suspend fun addNicheProfile(profile: NicheProfileEntity): Long = nicheProfileDao.insert(profile)
    suspend fun updateNicheProfile(profile: NicheProfileEntity) = nicheProfileDao.update(profile)
    suspend fun deleteNicheProfile(profile: NicheProfileEntity) = nicheProfileDao.delete(profile)
    suspend fun getNicheProfileById(id: Long) = nicheProfileDao.getNicheProfileById(id)

    // Social Accounts CRUD
    suspend fun addSocialAccount(account: SocialAccountEntity): Long = socialAccountDao.insert(account)
    suspend fun updateSocialAccount(account: SocialAccountEntity) = socialAccountDao.update(account)
    suspend fun deleteSocialAccount(account: SocialAccountEntity) = socialAccountDao.delete(account)

    // AI Accounts CRUD
    suspend fun addAiAccount(account: AiModelAccountEntity): Long = aiModelAccountDao.insert(account)
    suspend fun updateAiAccount(account: AiModelAccountEntity) = aiModelAccountDao.update(account)
    suspend fun deleteAiAccount(account: AiModelAccountEntity) = aiModelAccountDao.delete(account)

    // Scripts CRUD
    suspend fun addScript(script: ScriptProjectEntity): Long = scriptProjectDao.insert(script)
    suspend fun updateScript(script: ScriptProjectEntity) = scriptProjectDao.update(script)
    suspend fun deleteScript(script: ScriptProjectEntity) = scriptProjectDao.delete(script)

    suspend fun restoreAllFromBackup(
        scripts: List<ScriptProjectEntity>,
        aiAccounts: List<AiModelAccountEntity>,
        socialAccounts: List<SocialAccountEntity>,
        nicheProfiles: List<NicheProfileEntity>
    ) {
        if (aiAccounts.isNotEmpty()) aiModelAccountDao.insertAll(aiAccounts)
        if (socialAccounts.isNotEmpty()) socialAccountDao.insertAll(socialAccounts)
        if (nicheProfiles.isNotEmpty()) nicheProfileDao.insertAll(nicheProfiles)
        if (scripts.isNotEmpty()) scriptProjectDao.insertAll(scripts)
    }

    suspend fun checkAndSeedInitialData() {
        val aiCount = aiModelAccountDao.getCount()
        val socialCount = socialAccountDao.getCount()
        val scriptCount = scriptProjectDao.getCount()

        if (aiCount == 0 && socialCount == 0 && scriptCount == 0) {
            // Seed starter accounts
            val ai1 = AiModelAccountEntity(
                id = 1,
                provider = "Claude",
                accountEmail = "creator.tier1@example.com",
                accountLabel = "Claude 3.5 Sonnet (Main Hook Writer)",
                purposeOrPersona = "High viral retention hooks, psychological storytelling",
                subscriptionTier = "Pro",
                notes = "Primary account for US TikTok scripts"
            )
            val ai2 = AiModelAccountEntity(
                id = 2,
                provider = "ChatGPT",
                accountEmail = "agency.viral02@example.com",
                accountLabel = "ChatGPT Plus (Tech & Finance)",
                purposeOrPersona = "Technical summaries, bullet point script breakdowns",
                subscriptionTier = "Plus / Pro",
                notes = "Used for Instagram Reels & YouTube Shorts"
            )
            val ai3 = AiModelAccountEntity(
                id = 3,
                provider = "Gemini",
                accountEmail = "content.gemini99@example.com",
                accountLabel = "Gemini Advanced (UK Trends)",
                purposeOrPersona = "Cultural nuance adaptation, UK slang and timing",
                subscriptionTier = "Advanced",
                notes = "Used for London/UK targeted TikTok accounts"
            )
            aiModelAccountDao.insertAll(listOf(ai1, ai2, ai3))

            // Seed social channels
            val s1 = SocialAccountEntity(
                id = 1,
                platform = "TikTok",
                handle = "@ai_future_us",
                displayName = "AI Future USA",
                targetRegion = "USA",
                niche = "AI Tools & Productivity",
                notes = "Focused on 30s quick tool demos with US voiceover"
            )
            val s2 = SocialAccountEntity(
                id = 2,
                platform = "Instagram",
                handle = "@daily_hustle_uk",
                displayName = "Daily Hustle UK",
                targetRegion = "UK",
                niche = "Solopreneur & Side Hustles",
                notes = "Reels with high aesthetic typography"
            )
            val s3 = SocialAccountEntity(
                id = 3,
                platform = "YouTube",
                handle = "@deepdive_shorts",
                displayName = "DeepDive Shorts",
                targetRegion = "Global",
                niche = "Mindblowing Science & Tech",
                notes = "YouTube Shorts monetization focus"
            )
            val s4 = SocialAccountEntity(
                id = 4,
                platform = "Facebook",
                handle = "@viral_insights_page",
                displayName = "Viral Insights Page",
                targetRegion = "USA",
                niche = "Business Stories",
                notes = "FB Reels for 25-45 demographic"
            )
            socialAccountDao.insertAll(listOf(s1, s2, s3, s4))

            // Seed Niche Profiles (Tech & AI Empire USA, Finance & Solopreneur UK)
            val niche1 = NicheProfileEntity(
                id = 1,
                nicheName = "Tech & AI Empire",
                targetRegion = "USA",
                description = "High-retention AI tools and productivity gadgets for US market",
                tiktokHandle = "@tech_ai_usa",
                instagramHandle = "@tech_creators_us",
                facebookHandle = "@tech_breakthroughs",
                youtubeHandle = "@tech_shortz_us"
            )
            val niche2 = NicheProfileEntity(
                id = 2,
                nicheName = "Finance & Solopreneur",
                targetRegion = "UK",
                description = "UK business cases, solopreneur tech stacks and fintech",
                tiktokHandle = "@uk_wealth_hacks",
                instagramHandle = "@daily_finance_uk",
                facebookHandle = "@london_business_hub",
                youtubeHandle = "@solopreneur_uk"
            )
            nicheProfileDao.insertAll(listOf(niche1, niche2))

            // Seed sample scripts with clear AI & Niche attribution
            val script1 = ScriptProjectEntity(
                id = 1,
                title = "3 Secret AI Tools You Need in 2026",
                hook = "Stop scrolling if you spend more than 10 minutes editing video clips...",
                body = "Tool 1 cuts your dead silence automatically. Tool 2 generates dynamic b-roll with one click. Tool 3 transcribes and syncs captions in 90 languages.",
                callToAction = "Comment 'TOOLS' below and I'll send you the direct access links!",
                promptUsed = "Write a high-energy 25-second TikTok script about video productivity tools with a 2-second visual hook.",
                aiModelAccountId = 1,
                aiModelAccountEmail = "creator.tier1@example.com",
                aiProvider = "Claude",
                nicheId = 1,
                nicheName = "Tech & AI Empire",
                targetSocialAccountId = 1,
                targetSocialHandle = "@tech_ai_usa",
                targetPlatform = "TikTok",
                status = "SCRIPTED",
                tags = "ai, productivity, viral"
            )
            val script2 = ScriptProjectEntity(
                id = 2,
                title = "Why London Startups Are Switching to Solo Founders",
                hook = "In London right now, 1-person companies are outpacing 50-person agencies...",
                body = "Here is the exact stack: 1 LLM for copy, 1 agent for customer triage, and Stripe for payments. Total overhead is under £100 a month.",
                callToAction = "Save this reel before your boss finds out.",
                promptUsed = "Create a UK business reel script analyzing the solopreneur revolution in Shoreditch and Soho.",
                aiModelAccountId = 2,
                aiModelAccountEmail = "agency.viral02@example.com",
                aiProvider = "ChatGPT",
                nicheId = 2,
                nicheName = "Finance & Solopreneur",
                targetSocialAccountId = 2,
                targetSocialHandle = "@daily_finance_uk",
                targetPlatform = "Instagram",
                status = "RECORDED",
                tags = "uk, startups, finance"
            )
            val script3 = ScriptProjectEntity(
                id = 3,
                title = "The Quantum Computing Breakthrough Explained in 30s",
                hook = "Scientists just did something that physics textbooks said was impossible...",
                body = "Instead of standard silicon qubits, they trapped neutral atoms in optical tweezers, maintaining coherence 100x longer than IBM's previous benchmark.",
                callToAction = "Subscribe to Tech Shortz US for daily tech updates.",
                promptUsed = "Explain the recent neutral atom quantum benchmark in simple terms for YouTube Shorts with a punchy conclusion.",
                aiModelAccountId = 3,
                aiModelAccountEmail = "content.gemini99@example.com",
                aiProvider = "Gemini",
                nicheId = 1,
                nicheName = "Tech & AI Empire",
                targetSocialAccountId = 3,
                targetSocialHandle = "@tech_shortz_us",
                targetPlatform = "YouTube",
                status = "PUBLISHED",
                tags = "science, tech, youtube"
            )
            scriptProjectDao.insertAll(listOf(script1, script2, script3))
        }
    }
}
