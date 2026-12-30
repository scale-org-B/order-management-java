package com.shinesoft.attendance.web; // `web` は画面/HTTPリクエストを扱う層

import java.time.LocalDate; // 今日の日付を扱うJava標準クラス

import org.springframework.stereotype.Controller; // 画面表示用Controllerを示す
import org.springframework.ui.Model; // Controllerからテンプレートへ値を渡す入れ物
import org.springframework.web.bind.annotation.GetMapping; // HTTP GETのURLとメソッドを対応付ける
import org.springframework.web.bind.annotation.PostMapping; // HTTP POSTのURLとメソッドを対応付ける
import org.springframework.web.bind.annotation.RequestParam; // フォームから送られた値を受け取る

@Controller // 「画面を返すController」としてSpringに登録
public class HomeController {

    @GetMapping("/") // ブラウザが "/" にGETアクセスした時に呼ばれる
    public String index(Model model) {
        addAttendanceSummary(model);
        model.addAttribute("name", ""); // 初回表示では入力欄を空にする
        model.addAttribute("greetingMessage", "Spring Bootが画面を表示しました。");
        return "index"; // templates/index.html を表示（先頭に "/" は付けない）
    }

    @PostMapping("/greet") // フォームが "/greet" にPOST送信された時に呼ばれる
    public String greet(@RequestParam("name") String name, Model model) {
        addAttendanceSummary(model);

        String trimmedName = name.trim();
        model.addAttribute("name", trimmedName); // 入力した名前を画面へ戻す

        if (trimmedName.isEmpty()) {
            model.addAttribute("greetingMessage", "名前を入力してください。");
        } else {
            model.addAttribute("greetingMessage", trimmedName + "さん、Spring Bootへようこそ！");
        }

        return "index";
    }

    private void addAttendanceSummary(Model model) {
        model.addAttribute("workDate", LocalDate.now()); // "workDate" という名前で値を入れる。HTML側の ${workDate} と対応する
        model.addAttribute("statusLabel", "未出勤"); // "statusLabel" という名前で値を入れる。HTML側の ${statusLabel} と対応する
        model.addAttribute("startTime", "-"); // この体験では固定表示。HTML側の ${startTime} と対応する
        model.addAttribute("endTime", "-"); // この体験では固定表示。HTML側の ${endTime} と対応する
    }
}
