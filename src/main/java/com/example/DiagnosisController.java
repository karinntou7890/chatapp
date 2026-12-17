package com.example;

import java.io.IOException;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;

public class DiagnosisController {
    @FXML
    private Label welcomeLabel;

    @FXML
    private Label questionLabel;

    @FXML
    private Button option1Button;

    @FXML
    private Button option2Button;

    @FXML
    private Button option3Button;

    @FXML
    private Button option4Button;

    @FXML
    private Button option5Button;

    @FXML
    private Button option6Button;

    @FXML
    private Label hintLabel;

    @FXML
    private Label resultTitleLabel;

    @FXML
    private Label resultDetailLabel;

    @FXML
    private Label advisorLabel;

    @FXML
    private Label scoreBreakdownLabel;

    @FXML
    private Button backButton;

    @FXML
    private Button startChatButton;

    private final AccountStore accountStore = new AccountStore();

    private String nickname = "ゲスト";
    private int currentQuestionIndex = 0;
    private int selectedOptionIndex = -1;

    private final String[] questions = {
        "Q1. 悩んでいるとき、最初にどんな言葉をかけてほしい？",
        "Q2. 友達や周囲と意見が食い違ったとき、どうすることが多い？",
        "Q3. 新しいことに挑戦するとき、どんな進め方がしっくりくる？",
        "Q4. 自分の気持ちを誰かに話すとき、どんな感じが近い？",
        "Q5. 心が疲れているとき、一番ほっとするのはいつ？",
        "Q6. 友達に相談したいことがあるのに迷うのは、どんなとき？",
        "Q7. 目標や将来のことを考えるとき、どんなアプローチが好き？",
        "Q8. 相談が終わったあと、どんな状態になっていると嬉しい？"
    };

    private final String[][] options = {
        {
            "1. 「つらかったね、無理しないで」と優しく受け止めてほしい",
            "2. 「何が原因か、一緒に整理してみよう」と冷静に考えてほしい",
            "3. 「まずはこれやってみよ！」と明るく背中を押してほしい",
            "4. 「急がなくていいよ、言葉がまとまるまで待つね」と見守ってほしい",
            "5. 「みんな同じようなことで迷うよ」と安心感を分けてほしい",
            "6. 「別の見方をすると面白いかも！」と新しい視点をくれほしい"
        },
        {
            "1. 相手の気持ちを優先して、傷つけないように気をつける",
            "2. お互いの考えの理由や前提を整理して、納得点を探る",
            "3. 空気を変えようと、別の前向きな提案を出してみる",
            "4. 一度ひとりの時間に戻って、自分の本音を確かめる",
            "5. お互いの良いところを取り入れて、丸く収まる道を探す",
            "6. 「なぜそう考えるんだろう？」と相手の発想に興味を持つ"
        },
        {
            "1. 誰かと一緒に安心できる環境を作ってから始める",
            "2. メリットや手順、リスクを調べてから計画的に始める",
            "3. 完璧じゃなくても、まずは小さく試しながら進める",
            "4. 自分が納得できるまでじっくりイメージを固めてから動く",
            "5. 周囲と役割分担したり、相談しながら無理なく進める",
            "6. 面白そうな工夫や新しいやり方を試しながら進める"
        },
        {
            "1. 感情やモヤモヤをそのまま吐き出して共感してほしい",
            "2. 状況を順番に説明して、頭の中をスッキリさせたい",
            "3. テンポよく話しながら、前向きな気分になりたい",
            "4. 言葉を選びながら、自分のペースで少しずつ話したい",
            "5. 穏やかな雰囲気の中で、雑談も交えながら気楽に話したい",
            "6. いろんな可能性やアイデアを広げながらブレストしたい"
        },
        {
            "1. 温かい飲み物を飲んだり、安心できる人と話したりするとき",
            "2. やることが整理できて、頭の中が片付いたとき",
            "3. 体を動かしたり、気分転換して気持ちが切り替わったとき",
            "4. 静かな場所で、ひとりの時間をゆっくり過ごせるとき",
            "5. 気を使わずにいられる居心地のいい空間にいるとき",
            "6. 好きなことや新しい知識に触れてワクワクしているとき"
        },
        {
            "1. 「こんなこと言って重くならないかな？」と相手を気遣うとき",
            "2. 「うまく説明できる自信がない」と言葉がまとまらないとき",
            "3. 「相談するより自分で動いた方が早いかも」と思うとき",
            "4. 「まだ自分でも気持ちがはっきりしていない」と感じるとき",
            "5. 「場の空気や関係がギクシャクしたらどうしよう」と思うとき",
            "6. 「普通のアドバイスじゃ物足りないかも」と感じるとき"
        },
        {
            "1. 自分が大切にしたい価値観や心地よさを軸に考える",
            "2. 現状と理想のギャップを分解して、ステップを組み立てる",
            "3. 面白そう・やってみたいと思える可能性を広げていく",
            "4. 過去の経験や自分のクセを振り返りながら深く考える",
            "5. 周囲の人とのつながりやバランスの良さを大切に考える",
            "6. まだ知らない分野やユニークな選択肢を探しながら考える"
        },
        {
            "1. 「わかってもらえた」と心が温かくなっている",
            "2. 「次にやること」が明確になって迷いが減っている",
            "3. 「よし、やってみよう！」と前向きなエネルギーが湧いている",
            "4. 「自分の本当の気持ちに気づけた」と腑に落ちている",
            "5. 「肩の力が抜けて楽になった」と安心できている",
            "6. 「そんな考え方もあるのか！」と新しい発見がある"
        }
    };

    private final int[] answeredOptions = new int[questions.length];
    private final int[] scores = new int[6];

    private String diagnosedTypeName = "【繊細ヒーラータイプ】";
    private String recommendedAdvisorName = "ソラ（共感・癒やし担当）";
    private String recommendedTopic = "まずは今の気持ちをそのまま吐き出す";
    private String recommendedThemeClass = "theme-calm";

    private record DiagnosisProfile(
            String typeName,
            String description,
            String primaryAdvisor,
            String secondaryAdvisor,
            String recommendTopic,
            String themeClass
    ) {}

    @FXML
    private void initialize() {
        for (int i = 0; i < answeredOptions.length; i++) {
            answeredOptions[i] = -1;
        }
        setupOptionButtons();
        showCurrentQuestion();
    }

    private void setupOptionButtons() {
        Button[] optionButtons = {
            option1Button, option2Button, option3Button,
            option4Button, option5Button, option6Button
        };
        for (int i = 0; i < optionButtons.length; i++) {
            final int optionIdx = i;
            optionButtons[i].setOnMouseClicked((MouseEvent event) -> handleOptionClick(optionIdx, event.getClickCount()));
        }
    }

    private void handleOptionClick(int optionIdx, int clickCount) {
        selectedOptionIndex = optionIdx;
        highlightSelectedButton();

        if (clickCount == 2) {
            if (answeredOptions[currentQuestionIndex] != -1) {
                scores[answeredOptions[currentQuestionIndex]]--;
            }

            answeredOptions[currentQuestionIndex] = selectedOptionIndex;
            scores[selectedOptionIndex]++;

            currentQuestionIndex++;
            if (currentQuestionIndex < questions.length) {
                showCurrentQuestion();
            } else {
                finishDiagnosis();
            }
        }
    }

    @FXML
    private void onBackQuestion() {
        if (currentQuestionIndex <= 0) {
            return;
        }

        currentQuestionIndex--;

        int prevAnswer = answeredOptions[currentQuestionIndex];
        if (prevAnswer != -1) {
            scores[prevAnswer]--;
            answeredOptions[currentQuestionIndex] = -1;
        }

        setQuestionModeVisible(true);
        clearResultView();
        showCurrentQuestion();
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
        updateHeader();
    }

    private void updateHeader() {
        if (currentQuestionIndex < questions.length) {
            welcomeLabel.setText(nickname + "さんの性格診断（" + (currentQuestionIndex + 1) + " / " + questions.length + "問目）");
        }
    }

    private void showCurrentQuestion() {
        updateHeader();
        questionLabel.setText(questions[currentQuestionIndex]);
        option1Button.setText(options[currentQuestionIndex][0]);
        option2Button.setText(options[currentQuestionIndex][1]);
        option3Button.setText(options[currentQuestionIndex][2]);
        option4Button.setText(options[currentQuestionIndex][3]);
        option5Button.setText(options[currentQuestionIndex][4]);
        option6Button.setText(options[currentQuestionIndex][5]);

        backButton.setDisable(currentQuestionIndex == 0);
        selectedOptionIndex = answeredOptions[currentQuestionIndex];
        highlightSelectedButton();
    }

    private void highlightSelectedButton() {
        Button[] optionButtons = {
            option1Button, option2Button, option3Button,
            option4Button, option5Button, option6Button
        };
        for (int i = 0; i < optionButtons.length; i++) {
            if (i == selectedOptionIndex) {
                optionButtons[i].setStyle("-fx-border-color: #2b7de9; -fx-border-width: 2; -fx-background-color: #eaf3ff; -fx-font-weight: bold;");
            } else {
                optionButtons[i].setStyle("");
            }
        }
    }

    private void setQuestionModeVisible(boolean visible) {
        questionLabel.setVisible(visible);
        questionLabel.setManaged(visible);
        option1Button.setVisible(visible);
        option1Button.setManaged(visible);
        option2Button.setVisible(visible);
        option2Button.setManaged(visible);
        option3Button.setVisible(visible);
        option3Button.setManaged(visible);
        option4Button.setVisible(visible);
        option4Button.setManaged(visible);
        option5Button.setVisible(visible);
        option5Button.setManaged(visible);
        option6Button.setVisible(visible);
        option6Button.setManaged(visible);
        hintLabel.setVisible(visible);
        hintLabel.setManaged(visible);
    }

    private void clearResultView() {
        resultTitleLabel.setText("");
        resultDetailLabel.setText("");
        advisorLabel.setText("");
        scoreBreakdownLabel.setText("");
        startChatButton.setVisible(false);
        startChatButton.setManaged(false);
    }

    private void finishDiagnosis() {
        int maxScore = scores[0];
        int minScore = scores[0];
        for (int s : scores) {
            if (s > maxScore) maxScore = s;
            if (s < minScore) minScore = s;
        }

        int firstIndex = 0;
        int secondIndex = 1;
        if (scores[1] > scores[0]) {
            firstIndex = 1;
            secondIndex = 0;
        }
        for (int i = 2; i < scores.length; i++) {
            if (scores[i] > scores[firstIndex]) {
                secondIndex = firstIndex;
                firstIndex = i;
            } else if (scores[i] > scores[secondIndex]) {
                secondIndex = i;
            }
        }

        boolean isAllBalanced = (maxScore <= 2) && ((maxScore - minScore) <= 1);
        DiagnosisProfile profile = resolveProfile(isAllBalanced, firstIndex, secondIndex);

        diagnosedTypeName = profile.typeName();
        recommendedAdvisorName = profile.primaryAdvisor();
        recommendedTopic = profile.recommendTopic();
        recommendedThemeClass = profile.themeClass();

        AccountStore.AccountProfile existing = accountStore.findByNickname(nickname);
        AccountStore.CustomAdvisor existingCustom = (existing != null) ? existing.customAdvisor() : null;

        accountStore.save(new AccountStore.AccountProfile(
                nickname,
                diagnosedTypeName,
                recommendedAdvisorName,
                recommendedTopic,
                recommendedThemeClass,
                existingCustom
        ));

        welcomeLabel.setText(nickname + "さんの診断結果＆おすすめ（全31タイプ判定）");
        setQuestionModeVisible(false);

        resultTitleLabel.setText("あなたのタイプ：" + profile.typeName());
        resultDetailLabel.setText(
            profile.description() + "\n"
            + "おすすめ相談メニュー：「" + profile.recommendTopic() + "」"
        );

        advisorLabel.setText(
            "★ 第1おすすめ相談相手：" + profile.primaryAdvisor() + "\n"
            + "☆ 第2おすすめ相談相手：" + profile.secondaryAdvisor()
        );

        scoreBreakdownLabel.setText(
            "スコア → 共感:" + scores[0]
            + " / 整理:" + scores[1]
            + " / 行動:" + scores[2]
            + " / 内省:" + scores[3]
            + " / 調和:" + scores[4]
            + " / 探求:" + scores[5]
        );

        backButton.setDisable(false);
        startChatButton.setVisible(true);
        startChatButton.setManaged(true);
    }

    private DiagnosisProfile resolveProfile(boolean isAllBalanced, int first, int second) {
        if (isAllBalanced) {
            return new DiagnosisProfile(
                "【柔軟カメレオンタイプ】",
                "6つの要素すべてをバランスよく持ち合わせ、相手や状況に合わせて自然にスタンスを切り替えられる万能タイプです。",
                "ココモ（マルチ・パートナー）",
                "ソラ＆レン（共感と整理のペア）",
                "その日の気分に一番しっくりくる話し方を選ぶ",
                "theme-calm"
            );
        }

        String key = first + "-" + second;
        return switch (key) {
            case "0-1" -> new DiagnosisProfile(
                "【気配りプランナータイプ】",
                "相手の気持ちを大切にしながら、現実的な段取りや解決策もきちんと組み立てられる優しい現実派です。",
                "ソラ（共感・癒やし担当）",
                "レン（思考整理・ナビゲーター）",
                "気持ちを受け止めてもらったあと、無理のない予定を立てる",
                "theme-calm"
            );
            case "0-2" -> new DiagnosisProfile(
                "【ムードメーカー応援タイプ】",
                "人への共感力と明るさをあわせ持ち、周囲の空気を温めながら前向きに一歩踏み出せるタイプです。",
                "ソラ（共感・癒やし担当）",
                "ヒカリ（背中押し・応援担当）",
                "モヤモヤを吐き出して気分を切り替え、小さな行動を決める",
                "theme-social"
            );
            case "0-3" -> new DiagnosisProfile(
                "【繊細ヒーラータイプ】",
                "人の心の動きにとても敏感で、静かな環境でじっくり気持ちを受け止めてもらうと本来の力を発揮します。",
                "ソラ（共感・癒やし担当）",
                "シズク（内省・対話パートナー）",
                "安心できる空気の中で、今の感情をそのまま言葉にする",
                "theme-calm"
            );
            case "0-4" -> new DiagnosisProfile(
                "【優しさの調和サポータータイプ】",
                "誰に対しても温かく接し、周囲の人間関係が穏やかに保たれるよう自然に気を配れる癒やし系タイプです。",
                "ソラ（共感・癒やし担当）",
                "ココモ（マルチ・パートナー）",
                "気を使いすぎて疲れた心をゆるめて本音を休ませる",
                "theme-calm"
            );
            case "0-5" -> new DiagnosisProfile(
                "【想像力豊かな共感アーティストタイプ】",
                "人の感情に寄り添う優しさと、ユニークな発想力をあわせ持つ感受性豊かなタイプです。",
                "ソラ（共感・癒やし担当）",
                "ヒカリ（背中押し・応援担当）",
                "モヤモヤを自由な発想やたとえ話で軽くしてみる",
                "theme-social"
            );
            case "1-0" -> new DiagnosisProfile(
                "【思いやりナビゲータータイプ】",
                "論理的に状況を整理する力と、人の気持ちへの配慮を両立できる頼れる相談役タイプです。",
                "レン（思考整理・ナビゲーター）",
                "ソラ（共感・癒やし担当）",
                "人間関係や悩みのポイントを優しく整理して納得解を探す",
                "theme-future"
            );
            case "1-2" -> new DiagnosisProfile(
                "【スマート実行タイプ】",
                "原因や手順を素早く整理し、無駄なく行動に移すことができるスピード感あふれる合理派です。",
                "レン（思考整理・ナビゲーター）",
                "ヒカリ（背中押し・応援担当）",
                "目標までのステップを3つに分解して今日から動く",
                "theme-future"
            );
            case "1-3" -> new DiagnosisProfile(
                "【論理アナリストタイプ】",
                "物事の背景や本質を深く掘り下げ、筋道立てて納得いくまで考え抜く探究心旺盛なタイプです。",
                "レン（思考整理・ナビゲーター）",
                "シズク（内省・対話パートナー）",
                "モヤモヤの根本原因を構造化してスッキリさせる",
                "theme-future"
            );
            case "1-4" -> new DiagnosisProfile(
                "【冷静なバランサータイプ】",
                "感情に振り回されず全体を見渡し、みんなが納得しやすい公平な着地点を見つけられる調整役です。",
                "レン（思考整理・ナビゲーター）",
                "ココモ（マルチ・パートナー）",
                "絡まった状況を整理して無理のない落としどころを探る",
                "theme-future"
            );
            case "1-5" -> new DiagnosisProfile(
                "【ロジカル発明家タイプ】",
                "知識や仕組みを整理しながら、新しいアイデアや効率的なやり方を生み出すのが得意な知性派です。",
                "レン（思考整理・ナビゲーター）",
                "ヒカリ（背中押し・応援担当）",
                "既存の枠にとらわれない新しい解決策をブレストする",
                "theme-future"
            );
            case "2-0" -> new DiagnosisProfile(
                "【巻き込みリーダータイプ】",
                "行動力と人懐っこさを兼ね備え、周囲とコミュニケーションを取りながら前へ進むエネルギーを持っています。",
                "ヒカリ（背中押し・応援担当）",
                "ソラ（共感・癒やし担当）",
                "友達や周囲との関わりで試したい声かけを一緒に考える",
                "theme-social"
            );
            case "2-1" -> new DiagnosisProfile(
                "【チャレンジャー開拓タイプ】",
                "目標に向かって最短ルートを見極め、迷いすぎずに挑戦を続けられるバイタリティあふれるタイプです。",
                "ヒカリ（背中押し・応援担当）",
                "レン（思考整理・ナビゲーター）",
                "次のチャレンジに向けた具体的なアクションプランを作る",
                "theme-social"
            );
            case "2-3" -> new DiagnosisProfile(
                "【直感クリエイタータイプ】",
                "自分の中の確かな感覚やひらめきを大切にし、納得したテーマには一気に行動力を発揮するタイプです。",
                "ヒカリ（背中押し・応援担当）",
                "シズク（内省・対話パートナー）",
                "自分の直感やアイデアを言葉にして行動へつなげる",
                "theme-social"
            );
            case "2-4" -> new DiagnosisProfile(
                "【ポジティブ架け橋タイプ】",
                "明るい行動力で周囲の輪を広げ、人と人をつないで楽しい空気を作れる社交派タイプです。",
                "ヒカリ（背中押し・応援担当）",
                "ココモ（マルチ・パートナー）",
                "周囲との関係をもっと良くする気軽なアクションを決める",
                "theme-social"
            );
            case "2-5" -> new DiagnosisProfile(
                "【冒険フロンティアタイプ】",
                "好奇心のままに新しい世界へ飛び込み、やってみながら学びを広げていくエネルギッシュな探求者です。",
                "ヒカリ（背中押し・応援担当）",
                "レン（思考整理・ナビゲーター）",
                "ワクワクする新しい選択肢を1つ試してみる計画を立てる",
                "theme-social"
            );
            case "3-0" -> new DiagnosisProfile(
                "【静かな理解者タイプ】",
                "自分の内面と静かに向き合う深さと、他者の痛みに寄り添う温かさをあわせ持つ思慮深いタイプです。",
                "シズク（内省・対話パートナー）",
                "ソラ（共感・癒やし担当）",
                "急かされずに自分のペースで本音と気持ちを整理する",
                "theme-calm"
            );
            case "3-1" -> new DiagnosisProfile(
                "【哲学ストラテジストタイプ】",
                "自分の価値観や考えをじっくり深めたうえで、冷静に言葉や計画へ落とし込める堅実なタイプです。",
                "シズク（内省・対話パートナー）",
                "レン（思考整理・ナビゲーター）",
                "将来の軸や自分の強みをじっくり言語化する",
                "theme-future"
            );
            case "3-2" -> new DiagnosisProfile(
                "【マイペース探求タイプ】",
                "じっくり考えて自分なりの答えを見つけたあと、自分のペースで着実に一歩を踏み出せる芯の強いタイプです。",
                "シズク（内省・対話パートナー）",
                "ヒカリ（背中押し・応援担当）",
                "自分の本音を確かめてから、無理のない一歩を決める",
                "theme-calm"
            );
            case "3-4" -> new DiagnosisProfile(
                "【穏やかな観察者タイプ】",
                "一歩引いた視点から自分と周囲を静かに見守り、穏やかな空気と心の余白を大切にするタイプです。",
                "シズク（内省・対話パートナー）",
                "ココモ（マルチ・パートナー）",
                "周囲に合わせすぎて疲れた思考を静かにリセットする",
                "theme-calm"
            );
            case "3-5" -> new DiagnosisProfile(
                "【深淵のアイデアマンタイプ】",
                "独自の視点と深い思考力を持ち、他の人が気づかない本質や独創的な発想をじっくり育てるタイプです。",
                "シズク（内省・対話パートナー）",
                "レン（思考整理・ナビゲーター）",
                "頭の中にある独自の考えや疑問をゆっくり深掘りする",
                "theme-future"
            );
            case "4-0" -> new DiagnosisProfile(
                "【ほっこり寄り添いメディエータータイプ】",
                "場の空気を和らげながら一人ひとりの気持ちにも優しく寄り添える、安心感抜群のサポーターです。",
                "ココモ（マルチ・パートナー）",
                "ソラ（共感・癒やし担当）",
                "人間関係の気疲れをほぐして自分の気持ちを優先する",
                "theme-calm"
            );
            case "4-1" -> new DiagnosisProfile(
                "【スマート調整コーディネータータイプ】",
                "周囲の意見や状況を冷静に整理し、誰もが動きやすい環境を整えるのが得意な実務派バランサーです。",
                "ココモ（マルチ・パートナー）",
                "レン（思考整理・ナビゲーター）",
                "複数の予定や人間関係の優先順位をスッキリ整理する",
                "theme-future"
            );
            case "4-2" -> new DiagnosisProfile(
                "【軽やかチームビルダータイプ】",
                "協調性とフットワークの軽さを兼ね備え、周囲と協力しながら物事を前へ進めるムードメーカーです。",
                "ココモ（マルチ・パートナー）",
                "ヒカリ（背中押し・応援担当）",
                "周囲と気持ちよく関わるための最初の一言を決める",
                "theme-social"
            );
            case "4-3" -> new DiagnosisProfile(
                "【静かなる平和主義者タイプ】",
                "争いを好まず、自分の内面の落ち着きと周囲との穏やかな距離感を丁寧に守る思慮深いタイプです。",
                "ココモ（マルチ・パートナー）",
                "シズク（内省・対話パートナー）",
                "無理して周りに合わせている部分をそっと見直す",
                "theme-calm"
            );
            case "4-5" -> new DiagnosisProfile(
                "【柔軟な視点チェンジャータイプ】",
                "異なる意見や新しいアイデアを柔らかく受け入れ、面白がりながら調和を生み出せるオープンなタイプです。",
                "ココモ（マルチ・パートナー）",
                "ヒカリ（背中押し・応援担当）",
                "視点を変えて今の悩みを軽やかに捉え直してみる",
                "theme-social"
            );
            case "5-0" -> new DiagnosisProfile(
                "【好奇心あふれるストーリーテラータイプ】",
                "新しい発見や面白さを人と分かち合うのが好きで、人の心にも温かく寄り添える魅力的なタイプです。",
                "ヒカリ（背中押し・応援担当）",
                "ソラ（共感・癒やし担当）",
                "ワクワクする話題や新しい視点から気持ちをリフレッシュする",
                "theme-social"
            );
            case "5-1" -> new DiagnosisProfile(
                "【知的好奇心ストラテジストタイプ】",
                "「なぜそうなるのか？」を深く調べ、ロジカルに仕組みを解き明かして応用するのが得意な頭脳派です。",
                "レン（思考整理・ナビゲーター）",
                "シズク（内省・対話パートナー）",
                "気になるテーマや選択肢をロジカルに比較・分析する",
                "theme-future"
            );
            case "5-2" -> new DiagnosisProfile(
                "【ひらめき実験チャレンジャータイプ】",
                "思いついたアイデアをすぐ試してみる行動力と好奇心を持ち、試行錯誤そのものを楽しめるタイプです。",
                "ヒカリ（背中押し・応援担当）",
                "レン（思考整理・ナビゲーター）",
                "新しいアイデアを小さく試すための実験プランを作る",
                "theme-social"
            );
            case "5-3" -> new DiagnosisProfile(
                "【独自世界の思索クリエイタータイプ】",
                "自分の内面から湧き上がる独自の問いや世界観を大切にし、静かに深く考え続けるクリエイティブ派です。",
                "シズク（内省・対話パートナー）",
                "レン（思考整理・ナビゲーター）",
                "自分ならではの価値観やこだわりを言葉にして形にする",
                "theme-future"
            );
            default -> new DiagnosisProfile(
                "【自由自在のアイデアコネクタータイプ】",
                "さまざまな分野の知識や人の視点を自由につなぎ合わせ、新しい発想や空気を生み出す柔軟な探求者です。",
                "ココモ（マルチ・パートナー）",
                "ヒカリ（背中押し・応援担当）",
                "違う角度からのアイデアを出してモヤモヤを吹き飛ばす",
                "theme-social"
            );
        };
    }

    @FXML
    private void onStartChat() throws IOException {
        AccountStore.AccountProfile latestProfile = accountStore.findByNickname(nickname);
        if (latestProfile == null) {
            latestProfile = new AccountStore.AccountProfile(
                    nickname,
                    diagnosedTypeName,
                    recommendedAdvisorName,
                    recommendedTopic,
                    recommendedThemeClass,
                    null
            );
        }

        var loader = new FXMLLoader(getClass().getResource("session_mode.fxml"));
        Parent root = loader.load();

        SessionModeController modeController = loader.getController();
        modeController.setupFromProfile(latestProfile);

        Stage stage = (Stage) startChatButton.getScene().getWindow();
        Scene scene = new Scene(root, 640, 560);
        if (getClass().getResource("style.css") != null) {
            scene.getStylesheets().add(getClass().getResource("style.css").toExternalForm());
        }
        stage.setScene(scene);
    }
}