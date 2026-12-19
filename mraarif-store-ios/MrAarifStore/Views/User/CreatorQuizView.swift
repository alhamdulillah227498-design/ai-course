import SwiftUI

// Android CreatorQuizScreen (audit §12): top bar "Become a Creator" +
// YT & FB badge + points pill, language toggle nahi — EN + HI dono ek
// saath, progress card, question/option/result/limit cards exact.
// 30/day + 10/hour limit, sahi jawab = 10 points, auto-next countdown.

struct CreatorQuizView: View {
    @EnvironmentObject private var repository: StoreRepository
    @EnvironmentObject private var auth: AuthManager
    @Environment(\.dismiss) private var dismiss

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
        VStack(spacing: 0) {
            topBar
            ScrollView {
                VStack(spacing: 14) {
                    progressCard
                    if dailyLimitReached {
                        dailyLimitCard
                    } else if hourlyLimitReached && selectedOption == nil {
                        hourlyLimitCard
                    } else {
                        questionCard
                        if let selectedOption {
                            resultCard(
                                question: currentQuestion,
                                wasCorrect: selectedOption
                                    == currentQuestion.correctOptionIndex
                            )
                        }
                    }
                }
                .padding(16)
                .padding(.bottom, 100)
            }
        }
        .background(AppTheme.background)
        // Android me quiz fullscreen overlay hai — push hote hi
        // shell header hide + inset 0, quiz top bar seedha status
        // bar ke neeche se shuru hota hai.
        .studentShellHeaderInset()
        .navigationBarHidden(true)
        .onDisappear {
            autoNextTask?.cancel()
        }
    }

    // Audit §12.1 top bar.
    private var topBar: some View {
        HStack(spacing: 8) {
            Button {
                dismiss()
            } label: {
                Image(systemName: "arrow.left")
                    .font(.system(size: 20, weight: .semibold))
                    .foregroundStyle(AppTheme.textPrimary)
                    .frame(width: 38, height: 38)
            }
            .buttonStyle(.plain)
            VStack(alignment: .leading, spacing: 2) {
                HStack(spacing: 6) {
                    Text("Become a Creator")
                        .font(.system(size: 18, weight: .bold))
                        .foregroundStyle(AppTheme.textPrimary)
                    Text("YT & FB")
                        .font(.system(size: 10, weight: .heavy))
                        .foregroundStyle(StudentAndroidUI.amberDark)
                        .padding(.horizontal, 6)
                        .padding(.vertical, 2)
                        .background(Color(hex: 0xFEF3C7))
                        .clipShape(RoundedRectangle(cornerRadius: 8,
                                                    style: .continuous))
                }
                Text("Viral algorithm & monetization quiz")
                    .font(.system(size: 12))
                    .foregroundStyle(AppTheme.textSecondary)
            }
            Spacer()
            HStack(spacing: 5) {
                Image(systemName: "star.fill")
                    .font(.system(size: 16))
                    .foregroundStyle(StudentAndroidUI.amberDark)
                Text("\(points) pts")
                    .font(.system(size: 12, weight: .bold))
                    .foregroundStyle(AppTheme.textPrimary)
            }
            .padding(.horizontal, 10)
            .padding(.vertical, 5)
            .background(Color(light: 0xFAF5FF, dark: 0x262140))
            .clipShape(RoundedRectangle(cornerRadius: 20, style: .continuous))
            .overlay(
                RoundedRectangle(cornerRadius: 20, style: .continuous)
                    .stroke(Color(light: 0xDDD6FE, dark: 0x4C3D7A),
                            lineWidth: 1)
            )
            .padding(.trailing, 12)
        }
        .padding(.vertical, 6)
        .background(AppTheme.surface)
    }

    // Audit §12.3 progress card.
    private var progressCard: some View {
        VStack(alignment: .leading, spacing: 10) {
            HStack {
                Text("Daily Goal: \(dailyAnswered)/30 Questions")
                    .font(.system(size: 12, weight: .semibold))
                    .foregroundStyle(AppTheme.textPrimary)
                Spacer()
                Text("Hour: \(hourlyAnswered)/10")
                    .font(.system(size: 12, weight: .bold))
                    .foregroundStyle(AppTheme.textPrimary)
            }
            GeometryReader { geo in
                ZStack(alignment: .leading) {
                    RoundedRectangle(cornerRadius: 3, style: .continuous)
                        .fill(Color(light: 0xF1F5F9, dark: 0x222442))
                    RoundedRectangle(cornerRadius: 3, style: .continuous)
                        .fill(StudentAndroidUI.violet)
                        .frame(width: geo.size.width
                               * CGFloat(min(dailyAnswered, 30)) / 30)
                }
            }
            .frame(height: 6)
        }
        .padding(14)
        .background(AppTheme.surface)
        .clipShape(RoundedRectangle(cornerRadius: 16, style: .continuous))
        .overlay(
            RoundedRectangle(cornerRadius: 16, style: .continuous)
                .stroke(AppTheme.border, lineWidth: 1)
        )
    }

    // Audit §12.4-§12.5 question + options (EN + HI dono).
    private var questionCard: some View {
        let question = currentQuestion
        return VStack(alignment: .leading, spacing: 14) {
            HStack {
                Text("🎬 Creator Strategy Question")
                    .font(.system(size: 11, weight: .bold))
                    .foregroundStyle(AppTheme.brandPrimary)
                    .padding(.horizontal, 8)
                    .padding(.vertical, 4)
                    .background(Color(light: 0xEDE9FE, dark: 0x2E2452))
                    .clipShape(RoundedRectangle(cornerRadius: 8,
                                                style: .continuous))
                Spacer()
                if countdown > 0 {
                    Text("Next in \(countdown)s")
                        .font(.system(size: 11, weight: .bold))
                        .foregroundStyle(Color(hex: 0xB45309))
                        .padding(.horizontal, 8)
                        .padding(.vertical, 4)
                        .background(Color(hex: 0xFEF3C7))
                        .clipShape(RoundedRectangle(cornerRadius: 8,
                                                    style: .continuous))
                }
            }
            VStack(alignment: .leading, spacing: 8) {
                Text(question.questionEn)
                    .font(.system(size: 16, weight: .bold))
                    .foregroundStyle(AppTheme.textPrimary)
                Text(question.questionHi)
                    .font(.system(size: 14, weight: .medium))
                    .foregroundStyle(AppTheme.textSecondary)
            }
            ForEach(Array(question.optionsEn.enumerated()),
                    id: \.offset) { index, optionEn in
                optionButton(
                    index: index,
                    textEn: optionEn,
                    textHi: question.optionsHi.indices.contains(index)
                        ? question.optionsHi[index] : "",
                    question: question
                )
            }
        }
        .padding(18)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(AppTheme.surface)
        .clipShape(RoundedRectangle(cornerRadius: 20, style: .continuous))
        .overlay(
            RoundedRectangle(cornerRadius: 20, style: .continuous)
                .stroke(AppTheme.border, lineWidth: 1)
        )
    }

    private func optionButton(index: Int, textEn: String, textHi: String,
                              question: CreatorQuizQuestion) -> some View {
        let isSelected = selectedOption == index
        let isCorrect = index == question.correctOptionIndex
        let showResult = selectedOption != nil
        let background: Color = {
            if showResult && isCorrect {
                return Color(light: 0xF0FDF4, dark: 0x062E1A)
            }
            if showResult && isSelected && !isCorrect {
                return Color(light: 0xFEF2F2, dark: 0x3B1212)
            }
            return AppTheme.surface
        }()
        let borderColor: Color = {
            if showResult && isCorrect { return Color(hex: 0x22C55E) }
            if showResult && isSelected && !isCorrect {
                return Color(hex: 0xEF4444)
            }
            return AppTheme.border
        }()
        return Button {
            answer(index: index, question: question)
        } label: {
            HStack(spacing: 12) {
                ZStack {
                    RoundedRectangle(cornerRadius: 10, style: .continuous)
                        .fill(showResult && isCorrect
                              ? Color(hex: 0x22C55E)
                              : (showResult && isSelected
                                 ? Color(hex: 0xEF4444)
                                 : Color(light: 0xF1F5F9, dark: 0x222442)))
                        .frame(width: 32, height: 32)
                    if showResult && isCorrect {
                        Image(systemName: "checkmark")
                            .font(.system(size: 18, weight: .bold))
                            .foregroundStyle(.white)
                    } else if showResult && isSelected {
                        Image(systemName: "xmark")
                            .font(.system(size: 18, weight: .bold))
                            .foregroundStyle(.white)
                    } else {
                        Text(["A", "B", "C", "D"][min(index, 3)])
                            .font(.system(size: 13, weight: .bold))
                            .foregroundStyle(AppTheme.textPrimary)
                    }
                }
                VStack(alignment: .leading, spacing: 2) {
                    Text(textEn)
                        .font(.system(size: 14, weight: .semibold))
                        .foregroundStyle(showResult && isCorrect
                                         ? Color(hex: 0x22C55E)
                                         : AppTheme.textPrimary)
                        .multilineTextAlignment(.leading)
                    if !textHi.isEmpty {
                        Text(textHi)
                            .font(.system(size: 12))
                            .foregroundStyle(AppTheme.textSecondary)
                            .multilineTextAlignment(.leading)
                    }
                }
                Spacer()
            }
            .padding(14)
            .background(background)
            .clipShape(RoundedRectangle(cornerRadius: 16, style: .continuous))
            .overlay(
                RoundedRectangle(cornerRadius: 16, style: .continuous)
                    .stroke(borderColor, lineWidth: 1.2)
            )
            .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
        .disabled(selectedOption != nil)
    }

    // Audit §12.6 result card.
    private func resultCard(question: CreatorQuizQuestion,
                            wasCorrect: Bool) -> some View {
        VStack(alignment: .leading, spacing: 10) {
            HStack(spacing: 8) {
                Image(systemName: wasCorrect
                      ? "checkmark.circle.fill" : "lightbulb.fill")
                    .font(.system(size: 20))
                    .foregroundStyle(wasCorrect
                                     ? StudentAndroidUI.green16
                                     : StudentAndroidUI.amberDark)
                Text(wasCorrect
                     ? "Awesome! +10 Points Earned! 🌟"
                     : "Creator Strategy Tip 💡")
                    .font(.system(size: 14, weight: .bold))
                    .foregroundStyle(AppTheme.textPrimary)
            }
            Text(question.explanationEn)
                .font(.system(size: 13))
                .foregroundStyle(AppTheme.textPrimary)
            Text(question.explanationHi)
                .font(.system(size: 12))
                .foregroundStyle(AppTheme.textSecondary)
            HStack {
                Text(countdown > 0 ? "Auto next in \(countdown)s" : "")
                    .font(.system(size: 11, weight: .medium))
                    .foregroundStyle(AppTheme.textSecondary)
                Spacer()
                Button {
                    nextQuestion()
                } label: {
                    Text("Next Now ➔")
                        .font(.system(size: 12, weight: .bold))
                        .foregroundStyle(.white)
                        .padding(.horizontal, 14)
                        .padding(.vertical, 6)
                        .background(StudentAndroidUI.violet)
                        .clipShape(RoundedRectangle(cornerRadius: 10,
                                                    style: .continuous))
                }
                .buttonStyle(.plain)
            }
        }
        .padding(16)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(wasCorrect
                    ? Color(light: 0xF0FDF4, dark: 0x062E1A)
                    : Color(light: 0xFFFBEB, dark: 0x332305))
        .clipShape(RoundedRectangle(cornerRadius: 16, style: .continuous))
        .overlay(
            RoundedRectangle(cornerRadius: 16, style: .continuous)
                .stroke(wasCorrect
                        ? Color(hex: 0x86EFAC) : Color(hex: 0xFDE68A),
                        lineWidth: 1)
        )
    }

    // Audit §12.7 daily limit card.
    private var dailyLimitCard: some View {
        VStack(spacing: 12) {
            ZStack {
                Circle()
                    .fill(Color(hex: 0xFEF3C7))
                    .frame(width: 72, height: 72)
                Image(systemName: "trophy.fill")
                    .font(.system(size: 36))
                    .foregroundStyle(StudentAndroidUI.amberDark)
            }
            Text("Daily Limit Reached! 🎉")
                .font(.system(size: 20, weight: .bold))
                .foregroundStyle(AppTheme.textPrimary)
            Text("You have completed all 30 questions for today (\(dailyAnswered)/30). Excellent work mastering YouTube and Facebook creator strategies!")
                .font(.system(size: 13))
                .foregroundStyle(AppTheme.textSecondary)
                .multilineTextAlignment(.center)
            Text("Return tomorrow for 30 new creator questions and earn more points.")
                .font(.system(size: 12, weight: .semibold))
                .foregroundStyle(AppTheme.textPrimary)
                .multilineTextAlignment(.center)
            Button {
                dismiss()
            } label: {
                Text("Back to Home")
                    .font(.system(size: 14, weight: .bold))
                    .foregroundStyle(.white)
                    .frame(maxWidth: .infinity)
                    .padding(.vertical, 13)
                    .background(StudentAndroidUI.violet)
                    .clipShape(RoundedRectangle(cornerRadius: 12,
                                                style: .continuous))
            }
            .buttonStyle(.plain)
        }
        .padding(24)
        .frame(maxWidth: .infinity)
        .background(AppTheme.surface)
        .clipShape(RoundedRectangle(cornerRadius: 20, style: .continuous))
        .overlay(
            RoundedRectangle(cornerRadius: 20, style: .continuous)
                .stroke(AppTheme.border, lineWidth: 1)
        )
    }

    // Audit §12.8 hourly limit card.
    private var hourlyLimitCard: some View {
        let minutesLeft = 60 - Calendar.current.component(.minute, from: Date())
        return VStack(spacing: 12) {
            ZStack {
                Circle()
                    .fill(Color(light: 0xEDE9FE, dark: 0x2E2452))
                    .frame(width: 72, height: 72)
                Image(systemName: "clock.fill")
                    .font(.system(size: 34))
                    .foregroundStyle(AppTheme.brandPrimary)
            }
            Text("Hourly Batch Completed! ⏱️")
                .font(.system(size: 19, weight: .bold))
                .foregroundStyle(AppTheme.textPrimary)
                .multilineTextAlignment(.center)
            Text("You've answered 10/10 questions in this 1-hour window. Take a break to apply these strategies!")
                .font(.system(size: 13))
                .foregroundStyle(AppTheme.textSecondary)
                .multilineTextAlignment(.center)
            Text("Next 10 questions unlock in ~\(minutesLeft) minutes\n(Today's progress: \(dailyAnswered)/30)")
                .font(.system(size: 12))
                .foregroundStyle(AppTheme.textPrimary)
                .multilineTextAlignment(.center)
                .padding(12)
                .frame(maxWidth: .infinity)
                .background(Color(light: 0xF1F5F9, dark: 0x222442))
                .clipShape(RoundedRectangle(cornerRadius: 12,
                                            style: .continuous))
            Button {
                dismiss()
            } label: {
                Text("Back to Home")
                    .font(.system(size: 14, weight: .bold))
                    .foregroundStyle(AppTheme.textPrimary)
                    .frame(maxWidth: .infinity)
                    .padding(.vertical, 13)
                    .overlay(
                        RoundedRectangle(cornerRadius: 12, style: .continuous)
                            .stroke(AppTheme.border, lineWidth: 1)
                    )
            }
            .buttonStyle(.plain)
        }
        .padding(24)
        .frame(maxWidth: .infinity)
        .background(AppTheme.surface)
        .clipShape(RoundedRectangle(cornerRadius: 20, style: .continuous))
        .overlay(
            RoundedRectangle(cornerRadius: 20, style: .continuous)
                .stroke(AppTheme.border, lineWidth: 1)
        )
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
