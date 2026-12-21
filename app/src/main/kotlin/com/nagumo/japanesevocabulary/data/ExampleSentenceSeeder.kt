
package com.nagumo.japanesevocabulary.data

data class ExampleSentence(
    val kanji: String,
    val jlptLevel: String,
    val japanese: String,
    val reading: String,
    val meaning: String
)

object ExampleSentenceSeeder {

    val examples = listOf(

        ExampleSentence("海", "N5",
            "夏に海で泳ぎます。",
            "なつにうみでおよぎます。",
            "I swim in the sea in summer."),

        ExampleSentence("山", "N5",
            "あの山はとても高いです。",
            "あのやまはとてもたかいです。",
            "That mountain is very tall."),

        ExampleSentence("水", "N5",
            "毎朝、水を飲みます。",
            "まいあさ、みずをのみます。",
            "I drink water every morning."),

        ExampleSentence("花", "N5",
            "庭にきれいな花があります。",
            "にわにきれいなはながあります。",
            "There are beautiful flowers in the garden."),

        ExampleSentence("空", "N5",
            "今日は空が青いです。",
            "きょうはそらがあおいです。",
            "The sky is blue today."),

        ExampleSentence("猫", "N5",
            "私の猫はよく寝ます。",
            "わたしのねこはよくねます。",
            "My cat sleeps a lot."),

        ExampleSentence("犬", "N5",
            "犬と公園を歩きます。",
            "いぬとこうえんをあるきます。",
            "I walk in the park with my dog."),

        ExampleSentence("本", "N5",
            "毎晩、本を読みます。",
            "まいばん、ほんをよみます。",
            "I read a book every night."),

        ExampleSentence("学校", "N5",
            "私は毎日学校へ行きます。",
            "わたしはまいにちがっこうへいきます。",
            "I go to school every day."),

        ExampleSentence("友達", "N5",
            "友達と映画を見ました。",
            "ともだちとえいがをみました。",
            "I watched a movie with my friend."),

        ExampleSentence("先生", "N5",
            "先生は日本語を教えます。",
            "せんせいはにほんごをおしえます。",
            "The teacher teaches Japanese."),

        ExampleSentence("時間", "N5",
            "今、時間がありますか。",
            "いま、じかんがありますか。",
            "Do you have time now?"),

        ExampleSentence("今日", "N5",
            "今日はとても暑いです。",
            "きょうはとてもあついです。",
            "It is very hot today."),

        ExampleSentence("食べ物", "N5",
            "日本の食べ物が好きです。",
            "にほんのたべものがすきです。",
            "I like Japanese food."),

        ExampleSentence("電車", "N5",
            "電車で会社へ行きます。",
            "でんしゃでかいしゃへいきます。",
            "I go to work by train."),

        ExampleSentence("朝", "N5",
            "朝、六時に起きます。",
            "あさ、ろくじにおきます。",
            "I wake up at six in the morning."),

        ExampleSentence("夜", "N5",
            "夜は家で勉強します。",
            "よるはいえでべんきょうします。",
            "I study at home at night."),

        ExampleSentence("家", "N5",
            "私の家は駅の近くです。",
            "わたしのいえはえきのちかくです。",
            "My house is near the station."),

        ExampleSentence("会社", "N5",
            "父は会社で働いています。",
            "ちちはかいしゃではたらいています。",
            "My father works at a company."),

        ExampleSentence("名前", "N5",
            "あなたの名前は何ですか。",
            "あなたのなまえはなんですか。",
            "What is your name?"),

        ExampleSentence("天気", "N5",
            "明日は天気がいいでしょう。",
            "あしたはてんきがいいでしょう。",
            "The weather will probably be good tomorrow."),

        ExampleSentence("駅", "N5",
            "駅で友達を待っています。",
            "えきでともだちをまっています。",
            "I am waiting for my friend at the station."),

        ExampleSentence("車", "N5",
            "父は新しい車を買いました。",
            "ちちはあたらしいくるまをかいました。",
            "My father bought a new car."),

        ExampleSentence("電話", "N5",
            "後で電話をしてください。",
            "あとででんわをしてください。",
            "Please call me later."),

        ExampleSentence("食事", "N5",
            "家族と一緒に食事をします。",
            "かぞくといっしょにしょくじをします。",
            "I have a meal with my family.") ,

        // N4 — 25 example sentences

        ExampleSentence("経験", "N4",
            "日本で働いた経験があります。",
            "にほんではたらいたけいけんがあります。",
            "I have experience working in Japan."),

        ExampleSentence("必要", "N4",
            "旅行にはパスポートが必要です。",
            "りょこうにはぱすぽーとがひつようです。",
            "A passport is necessary for travel."),

        ExampleSentence("準備", "N4",
            "試験の準備をしています。",
            "しけんのじゅんびをしています。",
            "I am preparing for the exam."),

        ExampleSentence("安心", "N4",
            "無事に着いて安心しました。",
            "ぶじについてあんしんしました。",
            "I felt relieved that you arrived safely."),

        ExampleSentence("説明", "N4",
            "先生が文法を説明しました。",
            "せんせいがぶんぽうをせつめいしました。",
            "The teacher explained the grammar."),

        ExampleSentence("特別", "N4",
            "今日は特別な日です。",
            "きょうはとくべつなひです。",
            "Today is a special day."),

        ExampleSentence("最近", "N4",
            "最近、日本語の勉強を始めました。",
            "さいきん、にほんごのべんきょうをはじめました。",
            "I recently started studying Japanese."),

        ExampleSentence("連絡", "N4",
            "着いたら連絡してください。",
            "ついたられんらくしてください。",
            "Please contact me when you arrive."),

        ExampleSentence("途中", "N4",
            "学校へ行く途中で友達に会いました。",
            "がっこうへいくとちゅうでともだちにあいました。",
            "I met a friend on the way to school."),

        ExampleSentence("残念", "N4",
            "試合に負けて残念でした。",
            "しあいにまけてざんねんでした。",
            "I was disappointed that we lost the match."),

        ExampleSentence("運転", "N4",
            "父は毎日車を運転します。",
            "ちちはまいにちくるまをうんてんします。",
            "My father drives a car every day."),

        ExampleSentence("予約", "N4",
            "ホテルを予約しました。",
            "ほてるをよやくしました。",
            "I reserved a hotel."),

        ExampleSentence("利用", "N4",
            "毎朝、この電車を利用します。",
            "まいあさ、このでんしゃをりようします。",
            "I use this train every morning."),

        ExampleSentence("注意", "N4",
            "車に注意してください。",
            "くるまにちゅういしてください。",
            "Please watch out for cars."),

        ExampleSentence("文化", "N4",
            "日本の文化に興味があります。",
            "にほんのぶんかにきょうみがあります。",
            "I am interested in Japanese culture."),

        ExampleSentence("世界", "N4",
            "世界のいろいろな国へ行きたいです。",
            "せかいのいろいろなくにへいきたいです。",
            "I want to visit various countries around the world."),

        ExampleSentence("場合", "N4",
            "雨の場合は試合を中止します。",
            "あめのばあいはしあいをちゅうしします。",
            "The match will be canceled in case of rain."),

        ExampleSentence("意見", "N4",
            "あなたの意見を聞かせてください。",
            "あなたのいけんをきかせてください。",
            "Please tell me your opinion."),

        ExampleSentence("旅行", "N4",
            "来月、京都へ旅行します。",
            "らいげつ、きょうとへりょこうします。",
            "I will travel to Kyoto next month."),

        ExampleSentence("招待", "N4",
            "友達を誕生日パーティーに招待しました。",
            "ともだちをたんじょうびぱーてぃーにしょうたいしました。",
            "I invited my friend to a birthday party."),

        ExampleSentence("確認", "N4",
            "出発時間を確認してください。",
            "しゅっぱつじかんをかくにんしてください。",
            "Please confirm the departure time."),

        ExampleSentence("成功", "N4",
            "彼は実験に成功しました。",
            "かれはじっけんにせいこうしました。",
            "He succeeded in the experiment."),

        ExampleSentence("失敗", "N4",
            "料理に失敗しました。",
            "りょうりにしっぱいしました。",
            "I failed at cooking."),

        ExampleSentence("気持ち", "N4",
            "今日は気持ちがいいです。",
            "きょうはきもちがいいです。",
            "I feel good today."),

        ExampleSentence("規則", "N4",
            "学校の規則を守ってください。",
            "がっこうのきそくをまもってください。",
            "Please follow the school rules."),
      

        // N3 — 25 example sentences
        ExampleSentence("影響", "N3", "天気は私たちの生活に影響します。", "てんきはわたしたちのせいかつにえいきょうします。", "The weather affects our lives."),
        ExampleSentence("状況", "N3", "現在の状況を説明してください。", "げんざいのじょうきょうをせつめいしてください。", "Please explain the current situation."),
        ExampleSentence("解決", "N3", "みんなで問題を解決しました。", "みんなでもんだいをかいけつしました。", "We solved the problem together."),
        ExampleSentence("判断", "N3", "自分で判断してください。", "じぶんではんだんしてください。", "Please make your own decision."),
        ExampleSentence("努力", "N3", "夢のために毎日努力しています。", "ゆめのためにまいにちどりょくしています。", "I work hard every day for my dream."),
        ExampleSentence("関係", "N3", "彼とは長い関係があります。", "かれとはながいかんけいがあります。", "I have a long relationship with him."),
        ExampleSentence("原因", "N3", "事故の原因を調べています。", "じこのげんいんをしらべています。", "We are investigating the cause of the accident."),
        ExampleSentence("結果", "N3", "試験の結果が今日発表されます。", "しけんのけっかがきょうはっぴょうされます。", "The exam results will be announced today."),
        ExampleSentence("意識", "N3", "健康を意識して運動しています。", "けんこうをいしきしてうんどうしています。", "I exercise with my health in mind."),
        ExampleSentence("比較", "N3", "二つの商品を比較しました。", "ふたつのしょうひんをひかくしました。", "I compared two products."),
        ExampleSentence("提案", "N3", "新しい計画を提案しました。", "あたらしいけいかくをていあんしました。", "I proposed a new plan."),
        ExampleSentence("参加", "N3", "来週の会議に参加します。", "らいしゅうのかいぎにさんかします。", "I will participate in next week's meeting."),
        ExampleSentence("増加", "N3", "最近、外国人観光客が増加しています。", "さいきん、がいこくじんかんこうきゃくがぞうかしています。", "Recently, the number of foreign tourists has increased."),
        ExampleSentence("減少", "N3", "今年は事故の数が減少しました。", "ことしはじこのかずがげんしょうしました。", "The number of accidents decreased this year."),
        ExampleSentence("発展", "N3", "この町は大きく発展しました。", "このまちはおおきくはってんしました。", "This town has developed greatly."),
        ExampleSentence("目的", "N3", "日本へ行く目的は勉強です。", "にほんへいくもくてきはべんきょうです。", "My purpose in going to Japan is to study."),
        ExampleSentence("態度", "N3", "彼の態度はとても丁寧です。", "かれのたいどはとてもていねいです。", "His attitude is very polite."),
        ExampleSentence("責任", "N3", "自分の仕事に責任を持ちます。", "じぶんのしごとにせきにんをもちます。", "I take responsibility for my work."),
        ExampleSentence("印象", "N3", "彼女は明るい印象を与えます。", "かのじょはあかるいいんしょうをあたえます。", "She gives a cheerful impression."),
        ExampleSentence("調査", "N3", "大学で環境について調査しています。", "だいがくでかんきょうについてちょうさしています。", "I am researching the environment at university."),
        ExampleSentence("環境", "N3", "環境を守ることは大切です。", "かんきょうをまもることはたいせつです。", "Protecting the environment is important."),
        ExampleSentence("技術", "N3", "日本の技術について学びたいです。", "にほんのぎじゅつについてまなびたいです。", "I want to learn about Japanese technology."),
        ExampleSentence("情報", "N3", "インターネットで情報を集めました。", "いんたーねっとでじょうほうをあつめました。", "I collected information on the internet."),
        ExampleSentence("機会", "N3", "日本で働く機会があれば挑戦したいです。", "にほんではたらくきかいがあればちょうせんしたいです。", "If I get the opportunity to work in Japan, I want to try."),
        ExampleSentence("変化", "N3", "生活に大きな変化がありました。", "せいかつにおおきなへんかがありました。", "There was a big change in my life."),


                // N2 — 25 example sentences
        ExampleSentence("維持", "N2", "健康を維持するために、毎日運動しています。", "けんこうをいじするために、まいにちうんどうしています。", "I exercise every day to maintain my health."),
        ExampleSentence("傾向", "N2", "最近、若者の読書時間が減る傾向にあります。", "さいきん、わかもののどくしょじかんがへるけいこうにあります。", "Recently, young people tend to spend less time reading."),
        ExampleSentence("主張", "N2", "彼は自分の意見を強く主張しました。", "かれはじぶんのいけんをつよくしゅちょうしました。", "He strongly asserted his opinion."),
        ExampleSentence("状態", "N2", "機械は正常な状態で動いています。", "きかいはせいじょうなじょうたいでうごいています。", "The machine is operating in normal condition."),
        ExampleSentence("制度", "N2", "新しい制度が来月から始まります。", "あたらしいせいどがらいげつからはじまります。", "The new system will begin next month."),
        ExampleSentence("対象", "N2", "このサービスは学生を対象としています。", "このさーびすはがくせいをたいしょうとしています。", "This service is intended for students."),
        ExampleSentence("判断", "N2", "重要なことは慎重に判断するべきです。", "じゅうようなことはしんちょうにはんだんするべきです。", "Important matters should be judged carefully."),
        ExampleSentence("分析", "N2", "データを分析して結果をまとめました。", "でーたをぶんせきしてけっかをまとめました。", "I analyzed the data and summarized the results."),
        ExampleSentence("適切", "N2", "状況に応じて適切な方法を選びます。", "じょうきょうにおうじててきせつなほうほうをえらびます。", "I choose an appropriate method depending on the situation."),
        ExampleSentence("具体的", "N2", "計画について具体的に説明してください。", "けいかくについてぐたいてきにせつめいしてください。", "Please explain the plan specifically."),
        ExampleSentence("抽象的", "N2", "彼の説明は少し抽象的すぎます。", "かれのせつめいはすこしちゅうしょうてきすぎます。", "His explanation is a little too abstract."),
        ExampleSentence("特徴", "N2", "この製品の特徴を紹介します。", "このせいひんのとくちょうをしょうかいします。", "I will introduce the features of this product."),
        ExampleSentence("実施", "N2", "来月、新しいテストを実施します。", "らいげつ、あたらしいてすとをじっしします。", "We will conduct a new test next month."),
        ExampleSentence("改善", "N2", "生活習慣を改善したいです。", "せいかつしゅうかんをかいぜんしたいです。", "I want to improve my lifestyle."),
        ExampleSentence("評価", "N2", "先生は学生の努力を高く評価しました。", "せんせいはがくせいのどりょくをたかくひょうかしました。", "The teacher highly appreciated the students' efforts."),
        ExampleSentence("影響", "N2", "経済の変化は社会に大きな影響を与えます。", "けいざいのへんかはしゃかいにおおきなえいきょうをあたえます。", "Economic changes have a major impact on society."),
        ExampleSentence("範囲", "N2", "試験の範囲を確認してください。", "しけんのはんいをかくにんしてください。", "Please check the exam scope."),
        ExampleSentence("基準", "N2", "この会社は厳しい基準を設けています。", "このかいしゃはきびしいきじゅんをもうけています。", "This company has established strict standards."),
        ExampleSentence("資源", "N2", "限られた資源を大切に使いましょう。", "かぎられたしげんをたいせつにつかいましょう。", "Let's use limited resources carefully."),
        ExampleSentence("需要", "N2", "この地域では水の需要が増えています。", "このちいきではみずのじゅようがふえています。", "Demand for water is increasing in this region."),
        ExampleSentence("供給", "N2", "電力の供給が一時的に止まりました。", "でんりょくのきょうきゅうがいちじてきにとまりました。", "The electricity supply stopped temporarily."),
        ExampleSentence("債務", "N2", "会社は大きな債務を抱えています。", "かいしゃはおおきなさいむをかかえています。", "The company has a large debt."),
        ExampleSentence("交渉", "N2", "両社は契約について交渉しています。", "りょうしゃはけいやくについてこうしょうしています。", "The two companies are negotiating the contract."),
        ExampleSentence("契約", "N2", "来週、新しい契約を結ぶ予定です。", "らいしゅう、あたらしいけいやくをむすぶよていです。", "We plan to sign a new contract next week."),
        ExampleSentence("利益", "N2", "この事業は大きな利益を生みました。", "このじぎょうはおおきなりえきをうみました。", "This business generated a large profit."),
    
        // N1 — 25 example sentences
        ExampleSentence("促進", "N1", "政府は地域の経済発展を促進しています。", "せいふはちいきのけいざいはってんをそくしんしています。", "The government is promoting regional economic development."),
        ExampleSentence("妥協", "N1", "双方が妥協して問題を解決しました。", "そうほうがだきょうしてもんだいをかいけつしました。", "Both sides compromised and resolved the problem."),
        ExampleSentence("懸念", "N1", "専門家は環境への影響を懸念しています。", "せんもんかはかんきょうへのえいきょうをけねんしています。", "Experts are concerned about the environmental impact."),
        ExampleSentence("把握", "N1", "まず現状を正確に把握する必要があります。", "まずげんじょうをせいかくにはあくするひつようがあります。", "First, we need to accurately understand the current situation."),
        ExampleSentence("遂行", "N1", "彼は与えられた任務を最後まで遂行しました。", "かれはあたえられたにんむをさいごまですいこうしました。", "He carried out the assigned mission to the end."),
        ExampleSentence("概念", "N1", "この概念を理解するには時間がかかります。", "このがいねんをりかいするにはじかんがかかります。", "It takes time to understand this concept."),
        ExampleSentence("矛盾", "N1", "彼の説明にはいくつかの矛盾があります。", "かれのせつめいにはいくつかのむじゅんがあります。", "There are several contradictions in his explanation."),
        ExampleSentence("曖昧", "N1", "曖昧な返事では相手に伝わりません。", "あいまいなへんじではあいてにつたわりません。", "An ambiguous reply will not get the message across."),
        ExampleSentence("顕著", "N1", "今年は気温の上昇が顕著です。", "ことしはきおんのじょうしょうがけんちょです。", "The rise in temperature is remarkable this year."),
        ExampleSentence("著しい", "N1", "この地域では人口の減少が著しいです。", "このちいきではじんこうのげんしょうがいちじるしいです。", "The population decline in this region is remarkable."),
        ExampleSentence("徹底", "N1", "安全管理を徹底することが重要です。", "あんぜんかんりをてっていすることがじゅうようです。", "It is important to thoroughly enforce safety management."),
        ExampleSentence("根拠", "N1", "その主張には十分な根拠がありますか。", "そのしゅちょうにはじゅうぶんなこんきょがありますか。", "Is there sufficient evidence for that claim?"),
        ExampleSentence("措置", "N1", "政府は問題を防ぐための措置を取りました。", "せいふはもんだいをふせぐためのそちをとりました。", "The government took measures to prevent the problem."),
        ExampleSentence("遂げる", "N1", "彼女は長年の努力によって成功を遂げました。", "かのじょはながねんのどりょくによってせいこうをとげました。", "She achieved success through years of effort."),
        ExampleSentence("伴う", "N1", "新しい仕事には大きな責任が伴います。", "あたらしいしごとにはおおきなせきにんがともないます。", "A new job comes with great responsibility."),
        ExampleSentence("著作", "N1", "彼の著作は多くの言語に翻訳されています。", "かれのちょさくはおおくのげんごにほんやくされています。", "His works have been translated into many languages."),
        ExampleSentence("膨大", "N1", "研究には膨大な量のデータが必要です。", "けんきゅうにはぼうだいなりょうのでーたがひつようです。", "The research requires an enormous amount of data."),
        ExampleSentence("緩和", "N1", "新しい政策によって交通渋滞が緩和されました。", "あたらしいせいさくによってこうつうじゅうたいがかんわされました。", "Traffic congestion was eased by the new policy."),
        ExampleSentence("排除", "N1", "この計画では無駄を排除する必要があります。", "このけいかくではむだをはいじょするひつようがあります。", "We need to eliminate waste in this plan."),
        ExampleSentence("貢献", "N1", "彼は地域社会の発展に貢献しています。", "かれはちいきしゃかいのはってんにこうけんしています。", "He is contributing to the development of the local community."),
        ExampleSentence("介入", "N1", "政府が問題に介入しました。", "せいふがもんだいにかいにゅうしました。", "The government intervened in the matter."),
        ExampleSentence("模索", "N1", "私たちは新しい解決方法を模索しています。", "わたしたちはあたらしいかいけつほうほうをもさくしています。", "We are exploring a new way to solve the problem."),
        ExampleSentence("克服", "N1", "彼女は多くの困難を克服しました。", "かのじょはおおくのこんなんをこくふくしました。", "She overcame many difficulties."),
        ExampleSentence("促す", "N1", "先生は学生に積極的な参加を促しました。", "せんせいはがくせいにせっきょくてきなさんかをうながしました。", "The teacher encouraged students to participate actively."),
        ExampleSentence("著名", "N1", "彼は世界的に著名な研究者です。", "かれはせかいてきにちょめいなけんきゅうしゃです。", "He is a world-renowned researcher.")
    )
}
