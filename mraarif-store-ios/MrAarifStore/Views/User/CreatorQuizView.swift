import SwiftUI

// Android CreatorQuizScreen ka basic SwiftUI version: bilingual (EN/HI)
// creator-strategy questions, 30/day + 10/hour limit, sahi jawab = 10
// points, explanation + auto-next countdown.
// TODO(phase-2): Android CreatorQuizManager ka pura procedural question
// bank port karna hai; abhi 12 curated questions rotate hote hain.

struct CreatorQuizView: View {
    @EnvironmentObject private var repository: StoreRepository
    @EnvironmentObject private var auth: AuthManager

    @State private var languageHindi = false
    @State private var questionIndex = 0
    @State private var selectedOption: Int?
    @State private var points = StudentLocalStore.quizPoints
    @State private var dailyAnswered = StudentLocalStore.quizDailyAnswered
    @State private var hourlyAnswered = StudentLocalStore.quizHourlyAnswered
    @State private var countdown = 0
    @State private var autoNextTask: Task<Void, Never>?

    private var questions: [CreatorQuizQuestion] {
        StudentQuizBank.questions
    }

    private var currentQuestion: CreatorQuizQuestion {
        questions[questionIndex % questions.count]
    }

    private var dailyLimitReached: Bool { dailyAnswered >= 30 }
    private var hourlyLimitReached: Bool { hourlyAnswered >= 10 }

    var body: some View {
        ScrollView {
            VStack(spacing: 16) {
                headerSection
                if dailyLimitReached {
                    limitSection(
                        title: "Daily Limit Reached! 🎉",
                        detail: "Return tomorrow for 30 new creator questions and earn more points."
                    )
                } else if hourlyLimitReached && selectedOption == nil {
                    limitSection(
                        title: "Hourly Batch Completed! ⏱️",
                        detail: "Ek ghante me 10 questions ho gaye. Thodi der baad wapas aao."
                    )
                } else {
                    questionSection
                }
            }
            .padding(16)
            .padding(.bottom, 24)
        }
        .background(AppTheme.background)
        .navigationTitle("Creator Quiz")
        .navigationBarTitleDisplayMode(.inline)
        .onDisappear {
            autoNextTask?.cancel()
        }
    }

    private var headerSection: some View {
        VStack(spacing: 12) {
            HStack {
                VStack(alignment: .leading, spacing: 2) {
                    Text(repository.appSettings.quizTitle.isEmpty
                         ? "Become a Creator"
                         : repository.appSettings.quizTitle)
                        .font(.title3.bold())
                        .foregroundStyle(AppTheme.textPrimary)
                    Text("Viral algorithm & monetization quiz")
                        .font(.caption)
                        .foregroundStyle(AppTheme.textSecondary)
                }
                Spacer()
                Text("\(points) pts")
                    .font(.headline.bold())
                    .foregroundStyle(.white)
                    .padding(.horizontal, 14)
                    .padding(.vertical, 8)
                    .background(AppTheme.brandGradient)
                    .clipShape(Capsule())
            }
            HStack(spacing: 10) {
                progressChip(title: "Daily Goal: \(dailyAnswered)/30 Questions",
                             fraction: Double(dailyAnswered) / 30)
                progressChip(title: "Hour: \(hourlyAnswered)/10",
                             fraction: Double(hourlyAnswered) / 10)
            }
            Picker("Language", selection: $languageHindi) {
                Text("English").tag(false)
                Text("हिंदी").tag(true)
            }
            .pickerStyle(.segmented)
        }
        .padding(16)
        .studentCard()
    }

    private func progressChip(title: String, fraction: Double) -> some View {
        VStack(alignment: .leading, spacing: 6) {
            Text(title)
                .font(.caption.bold())
                .foregroundStyle(AppTheme.textPrimary)
            ProgressView(value: min(fraction, 1))
                .tint(AppTheme.brandPrimary)
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .padding(10)
        .background(AppTheme.surfaceVariant.opacity(0.6))
        .clipShape(RoundedRectangle(cornerRadius: 12, style: .continuous))
    }

    private func limitSection(title: String, detail: String) -> some View {
        StudentEmptyState(systemImage: "trophy.fill",
                          title: title,
                          detail: detail)
            .studentCard()
    }

    private var questionSection: some View {
        let question = currentQuestion
        let options = languageHindi ? question.optionsHi : question.optionsEn
        return VStack(alignment: .leading, spacing: 14) {
            Text("🎬 Creator Strategy Question")
                .font(.caption.bold())
                .foregroundStyle(AppTheme.brandPrimary)
            Text(languageHindi ? question.questionHi : question.questionEn)
                .font(.headline)
                .foregroundStyle(AppTheme.textPrimary)

            ForEach(Array(options.enumerated()), id: \.offset) { index, option in
                optionButton(index: index, text: option, question: question)
            }

            if let selectedOption {
                explanationSection(question: question,
                                   wasCorrect: selectedOption == question.correctOptionIndex)
            }
        }
        .padding(16)
        .frame(maxWidth: .infinity, alignment: .leading)
        .studentCard()
    }

    private func optionButton(index: Int,
                              text: String,
                              question: CreatorQuizQuestion) -> some View {
        let isSelected = selectedOption == index
        let isCorrect = index == question.correctOptionIndex
        let showResult = selectedOption != nil
        let background: Color = {
            if showResult && isCorrect { return AppTheme.accentSuccess.opacity(0.18) }
            if showResult && isSelected && !isCorrect { return AppTheme.accentCoral.opacity(0.18) }
            return AppTheme.surfaceVariant.opacity(0.6)
        }()
        let borderColor: Color = {
            if showResult && isCorrect { return AppTheme.accentSuccess }
            if showResult && isSelected && !isCorrect { return AppTheme.accentCoral }
            return AppTheme.border
        }()
        return Button {
            answer(index: index, question: question)
        } label: {
            HStack(spacing: 10) {
                Text(["A", "B", "C", "D"][min(index, 3)])
                    .font(.caption.bold())
                    .foregroundStyle(.white)
                    .frame(width: 26, height: 26)
                    .background(AppTheme.brandPrimary)
                    .clipShape(Circle())
                Text(text)
                    .font(.subheadline)
                    .foregroundStyle(AppTheme.textPrimary)
                    .multilineTextAlignment(.leading)
                Spacer()
                if showResult && isCorrect {
                    Image(systemName: "checkmark.circle.fill")
                        .foregroundStyle(AppTheme.accentSuccess)
                } else if showResult && isSelected {
                    Image(systemName: "xmark.circle.fill")
                        .foregroundStyle(AppTheme.accentCoral)
                }
            }
            .padding(12)
            .background(background)
            .clipShape(RoundedRectangle(cornerRadius: 14, style: .continuous))
            .overlay(
                RoundedRectangle(cornerRadius: 14, style: .continuous)
                    .stroke(borderColor, lineWidth: 1.2)
            )
        }
        .buttonStyle(.plain)
        .disabled(selectedOption != nil)
    }

    private func explanationSection(question: CreatorQuizQuestion,
                                    wasCorrect: Bool) -> some View {
        VStack(alignment: .leading, spacing: 10) {
            Text(wasCorrect ? "Correct! +10 points 🎉" : "Galat jawab — sahi jawab upar green me hai")
                .font(.subheadline.bold())
                .foregroundStyle(wasCorrect ? AppTheme.accentSuccess : AppTheme.accentCoral)
            Text(languageHindi ? question.explanationHi : question.explanationEn)
                .font(.subheadline)
                .foregroundStyle(AppTheme.textSecondary)
            StudentPrimaryButton(
                title: countdown > 0 ? "Next in \(countdown)s" : "Next Question",
                systemImage: "arrow.right.circle.fill"
            ) {
                nextQuestion()
            }
            if countdown > 0 {
                Text("Auto next in \(countdown)s")
                    .font(.caption)
                    .foregroundStyle(AppTheme.textMuted)
            }
        }
        .padding(.top, 4)
    }

    // MARK: - Actions

    private func answer(index: Int, question: CreatorQuizQuestion) {
        guard selectedOption == nil else { return }
        selectedOption = index
        let correct = index == question.correctOptionIndex
        StudentLocalStore.recordQuizAnswer(correct: correct)
        points = StudentLocalStore.quizPoints
        dailyAnswered = StudentLocalStore.quizDailyAnswered
        hourlyAnswered = StudentLocalStore.quizHourlyAnswered
        if let user = auth.currentUser {
            let total = points
            Task {
                await repository.studentSyncQuizPoints(user: user, points: total)
            }
        }
        startAutoNext()
    }

    private func startAutoNext() {
        autoNextTask?.cancel()
        countdown = 6
        autoNextTask = Task {
            while countdown > 0 {
                try? await Task.sleep(nanoseconds: 1_000_000_000)
                if Task.isCancelled { return }
                countdown -= 1
            }
            if !Task.isCancelled {
                nextQuestion()
            }
        }
    }

    private func nextQuestion() {
        autoNextTask?.cancel()
        countdown = 0
        selectedOption = nil
        questionIndex += 1
    }
}

// MARK: - Question bank (basic; Android bank se inspired curated set)

enum StudentQuizBank {
    static let questions: [CreatorQuizQuestion] = [
        CreatorQuizQuestion(
            id: "cq_yt_1",
            questionEn: "What is the primary factor the YouTube algorithm uses to recommend YouTube Shorts to a wider audience?",
            questionHi: "यूट्यूब एल्गोरिदम शॉर्ट्स (Shorts) को ज्यादा लोगों तक पहुंचाने के लिए सबसे ज्यादा किस चीज को देखता है?",
            optionsEn: [
                "Number of hashtags in the title",
                "Video file size and upload time",
                "Watched vs Swiped Away percentage & Average Percentage Viewed",
                "Channel subscriber count"
            ],
            optionsHi: [
                "टाइटल में हैशटैग की संख्या",
                "वीडियो फाइल साइज और अपलोड का समय",
                "देखा गया प्रतिशत (APV) और स्वाइप करने का अनुपात (Viewed vs Swiped Away)",
                "चैनल के कुल सब्सक्राइबर्स"
            ],
            correctOptionIndex: 2,
            explanationEn: "YouTube Shorts algorithm prioritizes 'Viewed vs Swiped Away' (over 70-80% is ideal) and Average Percentage Viewed (over 100%).",
            explanationHi: "यूट्यूब शॉर्ट्स में अगर लोग स्वाइप करने की जगह वीडियो को पूरा देखते हैं (80%+ APV), तो वीडियो तुरंत वायरल होती है।"
        ),
        CreatorQuizQuestion(
            id: "cq_yt_2",
            questionEn: "Under the YouTube Partner Program (YPP), how many public watch hours on long-form videos are required within the last 365 days for full monetization?",
            questionHi: "यूट्यूब पार्टनर प्रोग्राम (YPP) में फुल मोनेटाइजेशन के लिए पिछले 365 दिनों में कितने पब्लिक वॉच ऑवर्स चाहिए?",
            optionsEn: ["2,000 Watch Hours", "3,000 Watch Hours", "5,000 Watch Hours", "4,000 Watch Hours"],
            optionsHi: ["2,000 वॉच ऑवर्स", "3,000 वॉच ऑवर्स", "5,000 वॉच ऑवर्स", "4,000 वॉच ऑवर्स"],
            correctOptionIndex: 3,
            explanationEn: "Full YPP monetization requires 1,000 subscribers and 4,000 valid public watch hours in the last 12 months (or 10M Shorts views in 90 days).",
            explanationHi: "फुल मोनेटाइजेशन के लिए 1,000 सब्सक्राइबर्स के साथ 4,000 घंटे का वैलिड वॉच टाइम आवश्यक है।"
        ),
        CreatorQuizQuestion(
            id: "cq_yt_3",
            questionEn: "What does CTR stand for in YouTube Studio Analytics, and why is it important?",
            questionHi: "यूट्यूब स्टूडियो एनालिटिक्स में CTR का क्या मतलब है और यह क्यों महत्वपूर्ण है?",
            optionsEn: [
                "Content Traffic Revenue: Total money earned per video",
                "Click-Through Rate: The percentage of impressions that turned into views",
                "Channel Total Reach: How many people subscribed",
                "Creator Time Recorded: Total watch duration"
            ],
            optionsHi: [
                "Content Traffic Revenue: प्रति वीडियो कमाई",
                "Click-Through Rate: थंबनेल देखकर वीडियो पर क्लिक करने वालों का प्रतिशत",
                "Channel Total Reach: कितने लोगों ने सब्सक्राइब किया",
                "Creator Time Recorded: कुल रिकॉर्डिंग समय"
            ],
            correctOptionIndex: 1,
            explanationEn: "CTR (Click-Through Rate) measures how often viewers clicked your video after seeing your thumbnail. 4%-10% is typical; 10%+ is high performing.",
            explanationHi: "CTR बताता है कि जब यूट्यूब ने आपका थंबनेल लोगों को दिखाया तो कितने लोगों ने क्लिक किया। आकर्षक थंबनेल से CTR बढ़ता है।"
        ),
        CreatorQuizQuestion(
            id: "cq_yt_4",
            questionEn: "Which of the following niches typically yields the highest CPM / RPM on YouTube and Facebook?",
            questionHi: "यूट्यूब और फेसबुक पर सबसे ज्यादा CPM / कमाई किस केटेगरी (Niche) में मिलती है?",
            optionsEn: [
                "Daily Lifestyle Vlogging",
                "Comedy Pranks",
                "Gaming Gameplay without commentary",
                "Finance, Investing, Crypto & SaaS Software"
            ],
            optionsHi: [
                "डेली लाइफस्टाइल व्लॉगिंग",
                "कॉमेडी प्रैंक वीडियो",
                "बिना कमेंट्री का गेमिंग",
                "फाइनेंस, इन्वेस्टिंग, शेयर मार्केट और टेक सॉफ्टवेयर"
            ],
            correctOptionIndex: 3,
            explanationEn: "Finance, B2B software, insurance, and real estate have high advertiser competition, yielding high RPM.",
            explanationHi: "फाइनेंस, ट्रेडिंग और बिजनेस सॉफ्टवेयर पर एडवरटाइजर ज्यादा पैसे खर्च करते हैं, इसलिए इसमें प्रति व्यूज सबसे ज्यादा कमाई होती है।"
        ),
        CreatorQuizQuestion(
            id: "cq_fb_5",
            questionEn: "To monetize videos with In-Stream Ads on a Facebook Page, what is the minimum follower threshold?",
            questionHi: "फेसबुक पेज पर इन-स्ट्रीम ऐड्स (In-Stream Ads) से कमाई शुरू करने के लिए न्यूनतम कितने फॉलोअर्स चाहिए?",
            optionsEn: ["1,000 Followers", "5,000 Followers", "10,000 Followers", "25,000 Followers"],
            optionsHi: ["1,000 फॉलोअर्स", "5,000 फॉलोअर्स", "10,000 फॉलोअर्स", "25,000 फॉलोअर्स"],
            correctOptionIndex: 1,
            explanationEn: "Meta requires a minimum of 5,000 followers and 60,000 total eligible minutes viewed in the last 60 days for In-Stream Ads.",
            explanationHi: "फेसबुक इन-स्ट्रीम ऐड्स के लिए कम से कम 5,000 फॉलोअर्स और 60 दिन में 60,000 मिनट का वॉच टाइम चाहिए।"
        ),
        CreatorQuizQuestion(
            id: "cq_hook_6",
            questionEn: "What is the '3-Second Rule' in video editing for viral YouTube Shorts and Facebook Reels?",
            questionHi: "यूट्यूब शॉर्ट्स और रील्स में '3-सेकंड का नियम' (3-Second Hook Rule) क्या होता है?",
            optionsEn: [
                "Keeping the entire video duration under 3 seconds",
                "Pausing 3 seconds before talking",
                "Hooking the viewer immediately so they don't scroll away",
                "Adding 3 hashtags in the first comment"
            ],
            optionsHi: [
                "पूरी वीडियो की अवधि 3 सेकंड से कम रखना",
                "बोलने से पहले 3 सेकंड रुकना",
                "दर्शक को तुरंत हुक करना ताकि वह स्क्रॉल न करे",
                "पहले कमेंट में 3 हैशटैग डालना"
            ],
            correctOptionIndex: 2,
            explanationEn: "The first 3 seconds decide whether viewers stay or swipe. Start with the most interesting moment, a question, or a bold claim.",
            explanationHi: "पहले 3 सेकंड तय करते हैं कि दर्शक रुकेगा या स्वाइप करेगा। सबसे दिलचस्प पल या सवाल से शुरुआत करो।"
        ),
        CreatorQuizQuestion(
            id: "cq_ret_7",
            questionEn: "A video has high CTR but viewers leave in the first 30 seconds. What is the most likely problem?",
            questionHi: "एक वीडियो का CTR अच्छा है लेकिन दर्शक पहले 30 सेकंड में चले जाते हैं। सबसे संभावित समस्या क्या है?",
            optionsEn: [
                "Thumbnail/title promise does not match the video intro",
                "Video resolution is too high",
                "Too many subscribers",
                "Upload time was wrong"
            ],
            optionsHi: [
                "थंबनेल/टाइटल का वादा वीडियो की शुरुआत से मेल नहीं खाता",
                "वीडियो रिज़ॉल्यूशन बहुत ज्यादा है",
                "सब्सक्राइबर्स बहुत ज्यादा हैं",
                "अपलोड का समय गलत था"
            ],
            correctOptionIndex: 0,
            explanationEn: "Clickbait mismatch kills retention. The intro must immediately deliver what the thumbnail and title promised.",
            explanationHi: "क्लिकबेट और कंटेंट का मेल न होना रिटेंशन खत्म कर देता है। शुरुआत में वही दिखाओ जो थंबनेल ने वादा किया।"
        ),
        CreatorQuizQuestion(
            id: "cq_post_8",
            questionEn: "What is the best posting strategy for a new creator to grow on Shorts/Reels?",
            questionHi: "नए क्रिएटर के लिए Shorts/Reels पर बढ़ने की सबसे अच्छी पोस्टिंग रणनीति क्या है?",
            optionsEn: [
                "Post once a month, very polished",
                "Post consistently (daily) and double down on what works",
                "Delete videos that get low views in 1 hour",
                "Only post when a video is perfect"
            ],
            optionsHi: [
                "महीने में एक बार, बहुत पॉलिश्ड वीडियो",
                "रोज़ नियमित पोस्ट करो और जो चले उसी पर ज़ोर दो",
                "1 घंटे में कम व्यूज वाली वीडियो डिलीट कर दो",
                "सिर्फ परफेक्ट वीडियो ही पोस्ट करो"
            ],
            correctOptionIndex: 1,
            explanationEn: "Consistency gives the algorithm data and you practice. Analyse winners and repeat their format.",
            explanationHi: "नियमितता से एल्गोरिदम को डेटा मिलता है और आपको अभ्यास। जीतने वाले फॉर्मेट को दोहराओ।"
        ),
        CreatorQuizQuestion(
            id: "cq_thumb_9",
            questionEn: "Which thumbnail style usually gets the highest CTR?",
            questionHi: "कौन-सी थंबनेल शैली आमतौर पर सबसे ज्यादा CTR लाती है?",
            optionsEn: [
                "Many small texts and busy background",
                "One clear subject, big readable text (3-4 words), strong contrast",
                "Only the channel logo",
                "A screenshot from the middle of the video"
            ],
            optionsHi: [
                "बहुत सारा छोटा टेक्स्ट और भरा हुआ बैकग्राउंड",
                "एक साफ विषय, बड़ा पढ़ने योग्य टेक्स्ट (3-4 शब्द), तेज़ कंट्रास्ट",
                "सिर्फ चैनल का लोगो",
                "वीडियो के बीच का स्क्रीनशॉट"
            ],
            correctOptionIndex: 1,
            explanationEn: "Mobile viewers see tiny thumbnails. One subject + few big words + contrast wins clicks.",
            explanationHi: "मोबाइल पर थंबनेल छोटा दिखता है। एक विषय + कम बड़े शब्द + कंट्रास्ट क्लिक लाता है।"
        ),
        CreatorQuizQuestion(
            id: "cq_copy_10",
            questionEn: "What happens if you re-upload someone else's viral video without changes?",
            questionHi: "अगर आप किसी और की वायरल वीडियो बिना बदलाव के फिर से अपलोड करते हैं तो क्या होता है?",
            optionsEn: [
                "Nothing, it is allowed",
                "Copyright claim/strike and reused-content monetization rejection",
                "You get more subscribers automatically",
                "The algorithm boosts it more"
            ],
            optionsHi: [
                "कुछ नहीं, यह allowed है",
                "कॉपीराइट क्लेम/स्ट्राइक और reused-content मोनेटाइजेशन रिजेक्शन",
                "अपने आप सब्सक्राइबर्स बढ़ जाते हैं",
                "एल्गोरिदम उसे और बूस्ट करता है"
            ],
            correctOptionIndex: 1,
            explanationEn: "Reused content without transformation risks copyright strikes and YPP rejection. Add your own commentary/value.",
            explanationHi: "बिना बदलाव reused content से कॉपीराइट स्ट्राइक और YPP रिजेक्शन का खतरा है। अपनी कमेंट्री/वैल्यू जोड़ो।"
        ),
        CreatorQuizQuestion(
            id: "cq_analytics_11",
            questionEn: "In YouTube Analytics, which metric best shows how engaging your video is overall?",
            questionHi: "YouTube Analytics में कौन-सा मेट्रिक सबसे अच्छे से दिखाता है कि आपकी वीडियो कितनी engaging है?",
            optionsEn: [
                "Impressions only",
                "Average View Duration / Audience Retention",
                "Number of comments only",
                "Channel banner clicks"
            ],
            optionsHi: [
                "सिर्फ Impressions",
                "Average View Duration / Audience Retention",
                "सिर्फ कमेंट्स की संख्या",
                "चैनल बैनर क्लिक"
            ],
            correctOptionIndex: 1,
            explanationEn: "Retention shows where viewers stay or drop. Improving the drop-off points grows watch time and recommendations.",
            explanationHi: "रिटेंशन दिखाता है दर्शक कहाँ रुकते/जाते हैं। ड्रॉप-ऑफ पॉइंट सुधारने से वॉच टाइम और रिकमेंडेशन बढ़ते हैं।"
        ),
        CreatorQuizQuestion(
            id: "cq_fb_12",
            questionEn: "For Facebook Reels, which of these helps distribution the most?",
            questionHi: "Facebook Reels के लिए इनमें से क्या distribution में सबसे ज्यादा मदद करता है?",
            optionsEn: [
                "Watermarked videos from other apps",
                "Original vertical video with watch time, shares and comments",
                "Posting the same reel 10 times a day",
                "Very long captions with 50 hashtags"
            ],
            optionsHi: [
                "दूसरे ऐप्स के वॉटरमार्क वाले वीडियो",
                "ओरिजिनल वर्टिकल वीडियो जिसमें वॉच टाइम, शेयर और कमेंट आएं",
                "एक ही रील दिन में 10 बार पोस्ट करना",
                "50 हैशटैग वाले बहुत लंबे कैप्शन"
            ],
            correctOptionIndex: 1,
            explanationEn: "Meta prioritizes original content and meaningful interactions — watch time, shares and comments over watermarks/reposts.",
            explanationHi: "Meta ओरिजिनल कंटेंट और असली इंटरैक्शन — वॉच टाइम, शेयर, कमेंट — को प्राथमिकता देता है।"
        )
    ]
}
