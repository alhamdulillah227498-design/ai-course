package com.example.data.quiz

import com.example.data.local.LocalStore
import com.example.data.model.CreatorQuizQuestion
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

object CreatorQuizManager {

    private val baseQuestions = listOf(
        CreatorQuizQuestion(
            id = "cq_yt_1",
            questionEn = "What is the primary factor the YouTube algorithm uses to recommend YouTube Shorts to a wider audience?",
            questionHi = "यूट्यूब एल्गोरिदम शॉर्ट्स (Shorts) को ज्यादा लोगों तक पहुंचाने के लिए सबसे ज्यादा किस चीज को देखता है?",
            optionsEn = listOf(
                "Number of hashtags in the title",
                "Video file size and upload time",
                "Watched vs Swiped Away percentage & Average Percentage Viewed",
                "Channel subscriber count"
            ),
            optionsHi = listOf(
                "टाइटल में हैशटैग की संख्या",
                "वीडियो फाइल साइज और अपलोड का समय",
                "देखा गया प्रतिशत (APV) और स्वाइप करने का अनुपात (Viewed vs Swiped Away)",
                "चैनल के कुल सब्सक्राइबर्स"
            ),
            correctOptionIndex = 2,
            explanationEn = "YouTube Shorts algorithm prioritizes 'Viewed vs Swiped Away' (over 70-80% is ideal) and Average Percentage Viewed (over 100%).",
            explanationHi = "यूट्यूब शॉर्ट्स में अगर लोग स्वाइप करने की जगह वीडियो को पूरा देखते हैं (80%+ APV), तो वीडियो तुरंत वायरल होती है।"
        ),
        CreatorQuizQuestion(
            id = "cq_yt_2",
            questionEn = "Under the YouTube Partner Program (YPP), how many public watch hours on long-form videos are required within the last 365 days for full monetization?",
            questionHi = "यूट्यूब पार्टनर प्रोग्राम (YPP) में फुल मोनेटाइजेशन के लिए पिछले 365 दिनों में कितने पब्लिक वॉच ऑवर्स चाहिए?",
            optionsEn = listOf(
                "2,000 Watch Hours",
                "3,000 Watch Hours",
                "5,000 Watch Hours",
                "4,000 Watch Hours"
            ),
            optionsHi = listOf(
                "2,000 वॉच ऑवर्स",
                "3,000 वॉच ऑवर्स",
                "5,000 वॉच ऑवर्स",
                "4,000 वॉच ऑवर्स"
            ),
            correctOptionIndex = 3,
            explanationEn = "Full YPP monetization requires 1,000 subscribers and 4,000 valid public watch hours in the last 12 months (or 10M Shorts views in 90 days).",
            explanationHi = "फुल मोनेटाइजेशन के लिए 1,000 सब्सक्राइबर्स के साथ 4,000 घंटे का वैलिड वॉच टाइम आवश्यक है।"
        ),
        CreatorQuizQuestion(
            id = "cq_yt_3",
            questionEn = "What does CTR stand for in YouTube Studio Analytics, and why is it important?",
            questionHi = "यूट्यूब स्टूडियो एनालिटिक्स में CTR का क्या मतलब है और यह क्यों महत्वपूर्ण है?",
            optionsEn = listOf(
                "Content Traffic Revenue: Total money earned per video",
                "Click-Through Rate: The percentage of impressions that turned into views",
                "Channel Total Reach: How many people subscribed",
                "Creator Time Recorded: Total watch duration"
            ),
            optionsHi = listOf(
                "Content Traffic Revenue: प्रति वीडियो कमाई",
                "Click-Through Rate: थंबनेल देखकर वीडियो पर क्लिक करने वालों का प्रतिशत",
                "Channel Total Reach: कितने लोगों ने सब्सक्राइब किया",
                "Creator Time Recorded: कुल रिकॉर्डिंग समय"
            ),
            correctOptionIndex = 1,
            explanationEn = "CTR (Click-Through Rate) measures how often viewers clicked your video after seeing your thumbnail. 4%-10% is typical; 10%+ is high performing.",
            explanationHi = "CTR बताता है कि जब यूट्यूब ने आपका थंबनेल लोगों को दिखाया तो कितने लोगों ने क्लिक किया। आकर्षक थंबनेल से CTR बढ़ता है।"
        ),
        CreatorQuizQuestion(
            id = "cq_yt_4",
            questionEn = "Which of the following niches typically yields the highest CPM / RPM on YouTube and Facebook?",
            questionHi = "यूट्यूब और फेसबुक पर सबसे ज्यादा CPM / कमाई किस केटेगरी (Niche) में मिलती है?",
            optionsEn = listOf(
                "Daily Lifestyle Vlogging",
                "Comedy Pranks",
                "Gaming Gameplay without commentary",
                "Finance, Investing, Crypto & SaaS Software"
            ),
            optionsHi = listOf(
                "डेली लाइफस्टाइल व्लॉगिंग",
                "कॉमेडी प्रैंक वीडियो",
                "बिना कमेंट्री का गेमिंग",
                "फाइनेंस, इन्वेस्टिंग, शेयर मार्केट और टेक सॉफ्टवेयर"
            ),
            correctOptionIndex = 3,
            explanationEn = "Finance, B2B software, insurance, and real estate have high advertiser competition, yielding high RPM (often $10 to $30+).",
            explanationHi = "फाइनेंस, ट्रेडिंग और बिजनेस सॉफ्टवेयर पर एडवरटाइजर ज्यादा पैसे खर्च करते हैं, इसलिए इसमें प्रति व्यूज सबसे ज्यादा कमाई होती है।"
        ),
        CreatorQuizQuestion(
            id = "cq_fb_5",
            questionEn = "To monetize videos with In-Stream Ads on a Facebook Page, what is the minimum follower threshold?",
            questionHi = "फेसबुक पेज पर इन-स्ट्रीम ऐड्स (In-Stream Ads) से कमाई शुरू करने के लिए न्यूनतम कितने फॉलोअर्स चाहिए?",
            optionsEn = listOf(
                "1,000 Followers",
                "5,000 Followers",
                "10,000 Followers",
                "25,000 Followers"
            ),
            optionsHi = listOf(
                "1,000 फॉलोअर्स",
                "5,000 फॉलोअर्स",
                "10,000 फॉलोअर्स",
                "25,000 फॉलोअर्स"
            ),
            correctOptionIndex = 1,
            explanationEn = "Meta requires a minimum of 5,000 followers and 60,000 total eligible minutes viewed in the last 60 days for In-Stream Ads.",
            explanationHi = "फेसबुक इन-स्ट्रीम ऐड्स के लिए अब न्यूनतम 5,000 फॉलोअर्स और 60 दिन में 60,000 मिनट का वॉच टाइम चाहिए।"
        ),
        CreatorQuizQuestion(
            id = "cq_yt_6",
            questionEn = "What is the '3-Second Rule' in video editing for viral YouTube Shorts and Facebook Reels?",
            questionHi = "यूट्यूब शॉर्ट्स और रील्स में '3-सेकंड का नियम' (3-Second Hook Rule) क्या होता है?",
            optionsEn = listOf(
                "Keeping the entire video duration under 3 seconds",
                "Pausing 3 seconds before talking",
                "Hooking the viewer immediately so they don't scroll away",
                "Adding a 3-second black screen intro"
            ),
            optionsHi = listOf(
                "पूरा वीडियो सिर्फ 3 सेकंड का बनाना",
                "शुरू में 3 सेकंड चुप रहना",
                "पहले 3 सेकंड में धमाकेदार हुक देना ताकि दर्शक स्वाइप न करे",
                "3 सेकंड का ब्लैक स्क्रीन इंट्रो लगाना"
            ),
            correctOptionIndex = 2,
            explanationEn = "The first 3 seconds determine whether a user stays or scrolls. Use strong visual hooks, curiosity questions, or bold statements.",
            explanationHi = "दर्शक पहले 3 सेकंड में ही तय कर लेते हैं कि वीडियो देखना है या स्वाइप करना है। इसलिए शुरुआत में ही जिज्ञासा जगाना जरूरी है।"
        ),
        CreatorQuizQuestion(
            id = "cq_fb_7",
            questionEn = "On Facebook, what is considered 'Engagement Bait' that can penalize your Page's reach?",
            questionHi = "फेसबुक पर 'एंगेजमेंट बेट' (Engagement Bait) क्या है जिससे पेज की रीच गिर सकती है?",
            optionsEn = listOf(
                "Replying politely to genuine viewer questions",
                "Posting high definition 1080p videos",
                "Sharing original educational tutorials",
                "Asking users: 'Comment 1 for yes, 2 for no' or 'Tag a friend or bad luck'"
            ),
            optionsHi = listOf(
                "दर्शकों के सवालों का सही जवाब देना",
                "हाई क्वालिटी HD वीडियो अपलोड करना",
                "ऑरिजिनल एजुकेशनल ट्यूटोरियल डालना",
                "'कमेंट में 1 लिखो या अपने 5 दोस्तों को टैग करो' जैसी जबरदस्ती की मांग करना"
            ),
            correctOptionIndex = 3,
            explanationEn = "Facebook policies demote artificial engagement schemes like vote baiting, share baiting, or tag baiting.",
            explanationHi = "फेसबुक जबरदस्ती शेयर या कमेंट कराने वाले पोस्ट्स को 'Engagement Bait' मानकर पेज की रीच घटा देता है।"
        ),
        CreatorQuizQuestion(
            id = "cq_yt_8",
            questionEn = "What is the difference between a Copyright Strike and a Content ID Claim on YouTube?",
            questionHi = "यूट्यूब पर कॉपीराइट स्ट्राइक (Strike) और कंटेंट आईडी क्लेम (Claim) में क्या अंतर है?",
            optionsEn = listOf(
                "A claim immediately deletes your channel forever",
                "There is no difference, both terminate your account",
                "A strike affects channel standing; a claim usually redirects ad revenue to the copyright owner",
                "Strikes only apply to comments, not videos"
            ),
            optionsHi = listOf(
                "कंटेंट आईडी क्लेम से चैनल तुरंत डिलीट हो जाता है",
                "दोनों में कोई फर्क नहीं है",
                "स्ट्राइक से चैनल पर खतरा आता है, जबकि क्लेम में केवल वीडियो की कमाई ओनर को जाती है",
                "स्ट्राइक सिर्फ कमेंट्स पर लगती है"
            ),
            correctOptionIndex = 2,
            explanationEn = "3 Copyright strikes within 90 days lead to channel termination. Content ID claims simply route revenue or block the video in certain countries.",
            explanationHi = "90 दिनों में 3 कॉपीराइट स्ट्राइक आने पर चैनल टर्मिनेट हो सकता है, जबकि क्लेम में बस उस वीडियो की ऐड रेवेन्यू असली मालिक को चली जाती है।"
        ),
        CreatorQuizQuestion(
            id = "cq_yt_9",
            questionEn = "What is RPM in YouTube Studio, and how does it differ from CPM?",
            questionHi = "यूट्यूब स्टूडियो में RPM क्या है और यह CPM से कैसे अलग है?",
            optionsEn = listOf(
                "RPM is what the ADVERTISER pays YouTube per click",
                "RPM measures only live chat superchat donations",
                "RPM stands for Routine Playback Minutes",
                "RPM is what the CREATOR actually earns per 1,000 views after YouTube's 45% cut"
            ),
            optionsHi = listOf(
                "RPM वह पैसा है जो एडवरटाइजर गूगल को देता है",
                "RPM सिर्फ सुपरचैट की कमाई नापता है",
                "RPM का मतलब वीडियो की कुल लंबाई है",
                "RPM वह शुद्ध कमाई है जो क्रिएटर को प्रति 1,000 व्यूज पर मिलती है (यूट्यूब के शेयर के बाद)"
            ),
            correctOptionIndex = 3,
            explanationEn = "CPM is the price advertisers pay per 1,000 ad impressions. RPM is your actual take-home revenue per 1,000 total views across all monetization sources.",
            explanationHi = "CPM विज्ञापनदाता का खर्च है, जबकि RPM क्रिएटर की असली कमाई होती है जो उसे 1,000 व्यूज पर अपने बैंक खाते के लिए मिलती है।"
        ),
        CreatorQuizQuestion(
            id = "cq_yt_10",
            questionEn = "Which aspect ratio and minimum resolution is recommended for YouTube Shorts and Facebook Reels?",
            questionHi = "यूट्यूब शॉर्ट्स और फेसबुक रील्स के लिए सबसे बेस्ट आस्पेक्ट रेश्यो और रेजोल्यूशन क्या है?",
            optionsEn = listOf(
                "16:9 horizontal ratio (1920 x 1080 pixels)",
                "9:16 vertical ratio (1080 x 1920 pixels)",
                "4:3 standard ratio (800 x 600 pixels)",
                "1:1 square ratio (720 x 720 pixels)"
            ),
            optionsHi = listOf(
                "16:9 लैंडस्केप रेश्यो (1920 x 1080 पिक्सल)",
                "9:16 वर्टिकल रेश्यो (1080 x 1920 पिक्सल)",
                "4:3 पुराना टीवी रेश्यो",
                "1:1 चौकोर स्क्वायर रेश्यो"
            ),
            correctOptionIndex = 1,
            explanationEn = "Short-form vertical video platforms require a 9:16 aspect ratio at 1080x1920p resolution for crisp mobile display.",
            explanationHi = "मोबाइल स्क्रीन के पूरे डिस्प्ले का इस्तेमाल करने के लिए 9:16 रेश्यो (1080x1920) सबसे सही फॉर्मेट है।"
        ),
        CreatorQuizQuestion(
            id = "cq_yt_11",
            questionEn = "What is 'Pattern Interrupt' in video editing, and why do top creators use it?",
            questionHi = "वीडियो एडिटिंग में 'पैटर्न इंटरप्ट' (Pattern Interrupt) क्या होता है और बड़े क्रिएटर्स इसका उपयोग क्यों करते हैं?",
            optionsEn = listOf(
                "Cutting the video abruptly in the middle of a sentence",
                "Adding long silence to confuse the audience",
                "Changing camera angles, b-roll, zooms, or sound effects every 4-6 seconds to reset viewer attention",
                "Stopping video upload midway"
            ),
            optionsHi = listOf(
                "बोलते-बोलते अचानक वीडियो बंद कर देना",
                "वीडियो में लंबा सन्नाटा रखना",
                "हर 4-6 सेकंड में कैमरा एंगल, ज़ूम, बी-रोल या साउंड इफ़ेक्ट बदलकर ध्यान बनाए रखना",
                "अपलोडिंग बीच में ही रोक देना"
            ),
            correctOptionIndex = 2,
            explanationEn = "Pattern interrupts prevent viewer boredom, driving up audience retention and overall watch time.",
            explanationHi = "लगातार एक ही एंगल देखने से दर्शक बोर हो जाते हैं। ज़ूम-इन, साउंड और ग्राफ़िक्स बदलने से दर्शक वीडियो से चिपका रहता है।"
        ),
        CreatorQuizQuestion(
            id = "cq_fb_12",
            questionEn = "On Facebook, what is 'Original Content Policy' violation (Limited Originality of Content)?",
            questionHi = "फेसबुक पर 'लिमिटेड ओरिजिनैलिटी ऑफ कंटेंट' (LOC) का वॉयलेशन कब आता है?",
            optionsEn = listOf(
                "Re-uploading videos from other platforms without meaningful editing, commentary, or transformative value",
                "Recording your own face talking about tech news",
                "Using royalty-free music from Meta Sound Collection",
                "Posting more than 3 videos in one day"
            ),
            optionsHi = listOf(
                "दूसरों के वीडियो बिना अपनी आवाज़ या महत्वपूर्ण बदलाव के सीधे कॉपी-पेस्ट करना",
                "खुद का चेहरा दिखाकर टेक न्यूज़ बताना",
                "फेसबुक की फ्री साउंड लाइब्रेरी का इस्तेमाल करना",
                "एक दिन में 3 से ज्यादा वीडियो डालना"
            ),
            correctOptionIndex = 0,
            explanationEn = "Meta strictly penalizes unoriginal content scraped from TikTok, YouTube, or TV shows without significant transformative commentary.",
            explanationHi = "दूसरों के वीडियो बिना खुद की वैल्यू (कमेंट्री, एडिटिंग) के डालने पर फेसबुक मोनेटाइजेशन बंद कर देता है।"
        ),
        CreatorQuizQuestion(
            id = "cq_yt_13",
            questionEn = "What is the recommended maximum character length for YouTube video titles so they are not cut off on mobile devices?",
            questionHi = "यूट्यूब वीडियो टाइटल मोबाइल में कटे नहीं, इसके लिए कितने अक्षरों (Characters) का टाइटल सबसे बेस्ट माना जाता है?",
            optionsEn = listOf(
                "150 to 200 characters",
                "10 to 15 characters",
                "90 to 100 characters",
                "50 to 60 characters"
            ),
            optionsHi = listOf(
                "150 से 200 अक्षर",
                "10 से 15 अक्षर",
                "90 से 100 अक्षर",
                "50 से 60 अक्षर (Characters)"
            ),
            correctOptionIndex = 3,
            explanationEn = "YouTube titles cut off with '...' on mobile screens after approximately 50-60 characters. Place keywords and hooks at the start!",
            explanationHi = "मोबाइल पर 50-60 अक्षरों के बाद टाइटल कट जाता है, इसलिए मुख्य कीवर्ड्स और रोमांचक शब्द शुरू में ही लिखें।"
        ),
        CreatorQuizQuestion(
            id = "cq_yt_14",
            questionEn = "Where can creators find 100% royalty-free, copyright-safe music that can be monetized on YouTube without strikes?",
            questionHi = "यूट्यूब वीडियो में बैकग्राउंड म्यूजिक के लिए 100% कॉपीराइट-फ्री और सेफ संगीत कहाँ मिलता है?",
            optionsEn = listOf(
                "Downloading trending MP3s from random websites",
                "YouTube Audio Library inside YouTube Studio",
                "Recording songs playing on the radio",
                "Ripping audio from Bollywood movie trailers"
            ),
            optionsHi = listOf(
                "इंटरनेट से कोई भी ट्रेंडिंग MP3 गाना डाउनलोड करके",
                "यूट्यूब स्टूडियो के अंदर 'YouTube Audio Library'",
                "रेडियो या टीवी से गाना रिकॉर्ड करके",
                "बॉलीवुड फिल्मों के गानों का ऑडियो काटकर"
            ),
            correctOptionIndex = 1,
            explanationEn = "YouTube Studio Audio Library provides thousands of free music tracks and sound effects cleared for commercial monetization.",
            explanationHi = "यूट्यूब स्टूडियो की ऑडियो लाइब्रेरी में मौजूद सभी ट्रैक्स पूरी तरह लीगल, सेफ और मोनेटाइजेशन फ्रेंडली होते हैं।"
        ),
        CreatorQuizQuestion(
            id = "cq_yt_15",
            questionEn = "How does YouTube's 'Community Tab' help creators grow their channel reach?",
            questionHi = "यूट्यूब का 'कम्युनिटी टैब' (Community Tab) चैनल की रीच बढ़ाने में कैसे मदद करता है?",
            optionsEn = listOf(
                "It automatically generates ad revenue while you sleep",
                "It deletes inactive subscribers automatically",
                "Polls and image posts are shown to non-subscribers on the Home feed, bringing free exposure",
                "It allows you to bypass YouTube guidelines"
            ),
            optionsHi = listOf(
                "यह सोते समय अपने आप पैसे बनाता है",
                "यह इनएक्टिव सब्सक्राइबर्स को अपने आप हटाता है",
                "पोल्स (Polls) और इमेज पोस्ट्स गैर-सब्सक्राइबर्स को भी होम फीड पर दिखते हैं, जिससे नए लोग जुड़ते हैं",
                "यह कम्युनिटी गाइडलाइन्स को बायपास कर देता है"
            ),
            correctOptionIndex = 2,
            explanationEn = "YouTube heavily promotes interactive polls and community posts to viewers who haven't subscribed yet, driving free discovery.",
            explanationHi = "यूट्यूब कम्युनिटी पोल्स को बहुत वायरल करता है, जिससे लाखों नए दर्शक आपके चैनल को बिना वीडियो देखे भी डिस्कवर कर सकते हैं।"
        )
    )

    fun generateProceduralQuestion(index: Int): CreatorQuizQuestion {
        data class ProceduralTopic(
            val titleEn: String,
            val titleHi: String,
            val optionsEn: List<String>,
            val optionsHi: List<String>,
            val correctIdx: Int,
            val explanationEn: String,
            val explanationHi: String
        )

        val topics = listOf(
            ProceduralTopic(
                titleEn = "Why should creator thumbnails use contrasting colors and prominent facial emotion?",
                titleHi = "थंबनेल पर चेहरों के एक्सप्रेशन और हाई-कंट्रास्ट कलर्स क्यों जरूरी हैं?",
                optionsEn = listOf(
                    "It bypasses copyright filters on video audio",
                    "It instantly triggers human emotional curiosity and boosts CTR",
                    "It reduces video rendering duration",
                    "It automatically pins a top comment"
                ),
                optionsHi = listOf(
                    "यह ऑडियो पर कॉपीराइट फिल्टर से बचाता है",
                    "यह मानवीय भावनाओं और जिज्ञासा को जगाकर CTR (क्लिक दर) को बढ़ाता है",
                    "यह वीडियो रेंडरिंग का समय कम करता है",
                    "यह अपने आप पहला कमेंट पिन कर देता है"
                ),
                correctIdx = 1,
                explanationEn = "Expressive human faces and contrasting color palettes capture attention in cluttered mobile feeds.",
                explanationHi = "चेहरे के भाव और चमकदार रंग मोबाइल स्क्रीन पर तुरंत ध्यान आकर्षित करते हैं जिससे CTR बढ़ता है।"
            ),
            ProceduralTopic(
                titleEn = "How does creating a seamless audio/visual loop improve retention on YouTube Shorts?",
                titleHi = "शॉर्ट्स वीडियो में सीमलेस ऑडियो/विजुअल लूप (Loop) बनाने से क्या फायदा होता है?",
                optionsEn = listOf(
                    "It decreases cellular battery consumption for viewers",
                    "It allows you to post without writing a title",
                    "Viewers watch past 100% without noticing the end, boosting APV dramatically",
                    "It disables copyright claims on background music"
                ),
                optionsHi = listOf(
                    "यह देखने वालों की मोबाइल बैटरी बचाता है",
                    "यह बिना टाइटल लिखे वीडियो अपलोड करने देता है",
                    "दर्शक बिना जाने वीडियो को 100% से ज्यादा बार देख लेते हैं, जिससे APV बढ़ता है",
                    "यह बैकग्राउंड म्यूजिक पर कॉपीराइट क्लेम बंद कर देता है"
                ),
                correctIdx = 2,
                explanationEn = "When the end connects seamlessly to the start, viewers re-watch the opening seconds, pushing APV over 110%.",
                explanationHi = "जब वीडियो का अंत शुरुआत से जुड़ जाता है तो दर्शक दोबारा देखने लगते हैं, जिससे वॉच टाइम 100% से पार चला जाता है।"
            ),
            ProceduralTopic(
                titleEn = "Why is crisp audio quality more critical for viewer retention than 4K video?",
                titleHi = "दर्शक को वीडियो पर रोककर रखने के लिए 4K पिक्चर से ज्यादा अच्छी आवाज़ क्यों महत्वपूर्ण है?",
                optionsEn = listOf(
                    "Viewers tolerate moderate visual quality, but immediately leave videos with harsh or inaudible audio",
                    "Audio consumes less RAM on the YouTube server",
                    "Audio quality automatically grants you YouTube Partner Program status",
                    "YouTube deletes videos that do not have 128kbps stereo"
                ),
                optionsHi = listOf(
                    "दर्शक थोड़ी कम वीडियो क्वालिटी बर्दाश्त कर लेते हैं, लेकिन खराब आवाज़ होने पर तुरंत वीडियो बंद कर देते हैं",
                    "आवाज़ से यूट्यूब के सर्वर पर कम लोड पड़ता है",
                    "अच्छी आवाज़ से तुरंत बिना वॉच टाइम के पार्टनर प्रोग्राम मिल जाता है",
                    "यूट्यूब बिना 128kbps स्टीरियो वाले वीडियो डिलीट कर देता है"
                ),
                correctIdx = 0,
                explanationEn = "Studies show viewers click away within 4 seconds if voice quality is muffled, echoing, or unlistenable.",
                explanationHi = "खराब या गूंजती आवाज़ से दर्शक चिढ़ जाते हैं और 4 सेकंड के अंदर ही वीडियो छोड़कर चले जाते हैं।"
            ),
            ProceduralTopic(
                titleEn = "What role do the first 2 lines of video descriptions play in YouTube search rankings?",
                titleHi = "यूट्यूब सर्च में वीडियो डिस्क्रिप्शन की पहली 2 लाइनों की क्या भूमिका होती है?",
                optionsEn = listOf(
                    "They are converted directly into audio by Google AI",
                    "They hide the video from competitor channels",
                    "They are indexed with highest keyword weight and shown in search snippets",
                    "They determine the advertising RPM category"
                ),
                optionsHi = listOf(
                    "गूगल AI उन्हें सीधे ऑडियो में बदल देता है",
                    "वे वीडियो को विरोधी चैनलों से छिपा देती हैं",
                    "सर्च इंजन सबसे पहले इन्हें इंडेक्स करता है और सर्च रिजल्ट में स्निपेट के रूप में दिखाता है",
                    "वे वीडियो की ऐड रेवेन्यू केटेगरी तय करती हैं"
                ),
                correctIdx = 2,
                explanationEn = "YouTube search crawlers and mobile search snippets prioritize the first 120-150 characters of the description.",
                explanationHi = "सर्च रिजल्ट में डिस्क्रिप्शन की पहली 2 लाइनें ही दिखती हैं, इसलिए मुख्य कीवर्ड्स और वीडियो का सार यहीं होना चाहिए।"
            ),
            ProceduralTopic(
                titleEn = "How do Facebook Stars allow creators to monetize live streams and Reels directly from fans?",
                titleHi = "फेसबुक स्टार्स (Stars) से क्रिएटर रील्स और लाइव स्ट्रीम में फैंस से सीधे पैसे कैसे कमाते हैं?",
                optionsEn = listOf(
                    "Fans purchase virtual stars and gift them to the creator, paying $0.01 per star directly to your payout",
                    "Stars are free emojis that merely increase page likes",
                    "Stars automatically grant verified blue checkmark badges",
                    "Stars can only be redeemed for Facebook advertising credits"
                ),
                optionsHi = listOf(
                    "फैंस स्टार्स खरीदकर क्रिएटर को गिफ्ट करते हैं, और हर 1 स्टार पर क्रिएटर को $0.01 (लगभग 85 पैसे) मिलते हैं",
                    "स्टार्स सिर्फ फ्री इमोजी हैं जिनसे सिर्फ पेज लाइक्स बढ़ते हैं",
                    "स्टार्स मिलने से तुरंत वेरिफाइड ब्लू टिक मिल जाता है",
                    "स्टार्स के पैसे केवल फेसबुक पर ऐड्स चलाने में इस्तेमाल हो सकते हैं"
                ),
                correctIdx = 0,
                explanationEn = "Meta pays creators 1 cent ($0.01 USD) for every Star sent by viewers during Reels and Live streams.",
                explanationHi = "फेसबुक पर मिलने वाले प्रत्येक स्टार के बदले क्रिएटर को 1 सेंट (USD $0.01) की सीधी कमाई उनके बैंक खाते में मिलती है।"
            ),
            ProceduralTopic(
                titleEn = "What does a sudden drop or dip in the audience retention graph indicate in YouTube Studio?",
                titleHi = "यूट्यूब स्टूडियो में ऑडियंस रिटेंशन ग्राफ में अचानक आने वाला डिप (Dip) क्या दर्शाता है?",
                optionsEn = listOf(
                    "The YouTube server temporarily stopped working",
                    "That specific segment was boring, confusing, repetitive, or contained a sponsored segment viewers skipped",
                    "Viewers clicked the like button simultaneously",
                    "The video was downloaded offline by subscribers"
                ),
                optionsHi = listOf(
                    "यूट्यूब का सर्वर कुछ देर के लिए क्रैश हो गया था",
                    "वीडियो का वह हिस्सा बोरिंग था, गैर-जरूरी था या कोई ऐसा स्पॉन्सरशिप था जिसे लोगों ने स्किप कर दिया",
                    "सब्सक्राइबर्स ने एक साथ लाइक बटन दबाया था",
                    "वीडियो को ऑफलाइन डाउनलोड कर लिया गया था"
                ),
                correctIdx = 1,
                explanationEn = "Retention dips pinpoint exact timestamps where viewers lost interest or skipped forward. Use this to trim boring parts in future edits.",
                explanationHi = "रिटेंशन ग्राफ का डिप ठीक वही सेकंड दिखाता है जहां दर्शकों ने वीडियो छोड़ दिया या आगे बढ़ा दिया। इससे अगली वीडियो सुधारने में मदद मिलती है।"
            )
        )
        val selected = topics[index % topics.size]
        val salt = (index / topics.size) + 1

        val raw = CreatorQuizQuestion(
            id = "cq_dyn_${index}_$salt",
            questionEn = "${selected.titleEn} (Mastery Level $salt)",
            questionHi = "${selected.titleHi} (लेवल $salt)",
            optionsEn = selected.optionsEn,
            optionsHi = selected.optionsHi,
            correctOptionIndex = selected.correctIdx,
            explanationEn = selected.explanationEn,
            explanationHi = selected.explanationHi
        )
        return shuffleQuestionOptions(raw)
    }

    fun shuffleQuestionOptions(q: CreatorQuizQuestion): CreatorQuizQuestion {
        val count = minOf(q.optionsEn.size, q.optionsHi.size)
        if (count < 2) return q

        // Uniformly pick which option slot (0, 1, 2, or 3) will hold the correct answer
        val targetSlot = kotlin.random.Random.nextInt(count)

        // Remaining option slots (excluding targetSlot) shuffled
        val otherSlots = (0 until count).filter { it != targetSlot }.shuffled()

        // Original indices of the incorrect options shuffled
        val safeOrigCorrect = if (q.correctOptionIndex in 0 until count) q.correctOptionIndex else 0
        val incorrectOrigIndices = (0 until count).filter { it != safeOrigCorrect }.shuffled()

        val newOrder = IntArray(count)
        newOrder[targetSlot] = safeOrigCorrect
        for (i in otherSlots.indices) {
            newOrder[otherSlots[i]] = incorrectOrigIndices[i]
        }

        val newOptionsEn = (0 until count).map { q.optionsEn[newOrder[it]] }
        val newOptionsHi = (0 until count).map { q.optionsHi[newOrder[it]] }

        return q.copy(
            optionsEn = newOptionsEn,
            optionsHi = newOptionsHi,
            correctOptionIndex = targetSlot
        )
    }

    /**
     * Gets the next active question for this user:
     * - Respects hourly limit (max 10 questions per hour)
     * - Respects daily limit (max 30 questions per day)
     * - Avoids repeating questions the user already answered
     */
    fun getNextQuestion(localStore: LocalStore, userId: String): QuizStatus {
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val dailyCount = localStore.getQuizDailyCount(userId, todayStr)
        if (dailyCount >= 30) {
            return QuizStatus.DailyLimitReached(dailyCount, 30)
        }

        val (hourlyCount, windowStart) = localStore.getQuizHourlyCount(userId)
        if (hourlyCount >= 10) {
            val elapsed = System.currentTimeMillis() - windowStart
            val remainingMs = maxOf(0L, (3600 * 1000L) - elapsed)
            val remainingMinutes = (remainingMs / (60 * 1000L)).toInt() + 1
            return QuizStatus.HourlyLimitReached(hourlyCount, 10, remainingMinutes, dailyCount, 30)
        }

        val answeredIds = localStore.getAnsweredQuestionIds(userId)
        val availableBase = baseQuestions.filter { !answeredIds.contains(it.id) }

        val rawQuestion = if (availableBase.isNotEmpty()) {
            availableBase.shuffled().first()
        } else {
            // Generate next unrepeated procedural question
            var candidateIndex = answeredIds.size
            var q = generateProceduralQuestion(candidateIndex)
            while (answeredIds.contains(q.id)) {
                candidateIndex++
                q = generateProceduralQuestion(candidateIndex)
            }
            q
        }

        val question = shuffleQuestionOptions(rawQuestion)

        return QuizStatus.Ready(
            question = question,
            hourlyAnswered = hourlyCount,
            hourlyMax = 10,
            dailyAnswered = dailyCount,
            dailyMax = 30
        )
    }

    fun submitAnswer(
        localStore: LocalStore,
        userId: String,
        question: CreatorQuizQuestion,
        selectedOptionIndex: Int
    ): QuizResult {
        val isCorrect = selectedOptionIndex == question.correctOptionIndex
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

        localStore.markQuestionAnswered(userId, question.id)
        localStore.incrementQuizHourlyCount(userId)
        val newDailyCount = localStore.incrementQuizDailyCount(userId, todayStr)

        val pointsEarned = if (isCorrect) 10 else 0
        val totalPoints = if (isCorrect) localStore.addQuizPoints(userId, 10) else localStore.getQuizPoints(userId)

        return QuizResult(
            isCorrect = isCorrect,
            pointsEarned = pointsEarned,
            totalPoints = totalPoints,
            correctOptionIndex = question.correctOptionIndex,
            explanationEn = question.explanationEn,
            explanationHi = question.explanationHi,
            delaySeconds = if (isCorrect) 2 else 5,
            dailyProgress = newDailyCount
        )
    }
}

sealed class QuizStatus {
    data class Ready(
        val question: CreatorQuizQuestion,
        val hourlyAnswered: Int,
        val hourlyMax: Int,
        val dailyAnswered: Int,
        val dailyMax: Int
    ) : QuizStatus()

    data class HourlyLimitReached(
        val count: Int,
        val max: Int,
        val minutesRemaining: Int,
        val dailyCount: Int,
        val dailyMax: Int
    ) : QuizStatus()

    data class DailyLimitReached(
        val count: Int,
        val max: Int
    ) : QuizStatus()
}

data class QuizResult(
    val isCorrect: Boolean,
    val pointsEarned: Int,
    val totalPoints: Int,
    val correctOptionIndex: Int,
    val explanationEn: String,
    val explanationHi: String,
    val delaySeconds: Int,
    val dailyProgress: Int
)
