import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class JBM {

    // 50 Bangla letters (vowels, consonants and special signs)
    // \u09DC, \u09DD, \u09DF are the precomposed letters: ড়, ঢ়, য়
    private static final String BANGLA_50 =
            "অ আ ই ঈ উ ঊ ঋ এ ঐ ও ঔ ক খ গ ঘ ঙ চ ছ জ ঝ ঞ ট ঠ ড ঢ ণ ত থ দ ধ ন "
          + "প ফ ব ভ ম য র ল শ ষ স হ \u09DC \u09DD \u09DF ৎ ং ঃ ঁ";

    // Build English letters (A a B b ... Z z) with a loop
    private static List<String> getEnglishLetters() {
        List<String> letters = new ArrayList<>();
        for (char c = 'A'; c <= 'Z'; c++) {
            letters.add(c + " " + Character.toLowerCase(c));
        }
        return letters;
    }

    // Convert a list of strings to a JavaScript array literal
    private static String toJsArray(List<String> items) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append("\"").append(items.get(i)).append("\"");
        }
        return sb.append("]").toString();
    }

    public static void main(String[] args) throws IOException {
        List<String> banglaLetters = List.of(BANGLA_50.split(" "));
        List<String> englishLetters = getEnglishLetters();

        // Insert the Java-generated data into the HTML template
        String html = HTML_TEMPLATE
                .replace("__BANGLA__", toJsArray(banglaLetters))
                .replace("__ENGLISH__", toJsArray(englishLetters));

        Path output = Path.of("index.html");
        Files.writeString(output, html, StandardCharsets.UTF_8);
        System.out.println("Created: " + output.toAbsolutePath());
    }

    private static final String HTML_TEMPLATE = """
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Bangla and English Typing Practice</title>
<style>
  * { box-sizing: border-box; }
  body {
    margin: 0; min-height: 100vh; color: #e5e7eb;
    font-family: "Segoe UI", Roboto, Arial, "Noto Sans Bengali", "Kalpurush", "Nirmala UI", sans-serif;
    background: radial-gradient(circle at top, #1e3a8a 0%, #0f172a 45%, #020617 100%);
    background-attachment: fixed;
  }
  .wrap { max-width: 860px; margin: 0 auto; padding: 24px 16px 40px; }

  header { text-align: center; margin-bottom: 22px; }
  header h1 { margin: 0 0 6px; font-size: 28px; color: #f8fafc; letter-spacing: 0.3px; }
  header p { margin: 0; color: #94a3b8; font-size: 15px; }

  .card {
    background: rgba(30, 41, 59, 0.85); border: 1px solid #334155;
    border-radius: 14px; padding: 20px; margin-bottom: 18px;
    box-shadow: 0 10px 30px rgba(0, 0, 0, 0.35);
  }

  .controls { display: flex; gap: 10px; flex-wrap: wrap; align-items: center; }
  .controls label { font-weight: 600; color: #cbd5e1; }
  select, .btn {
    padding: 10px 14px; font-size: 15px; border-radius: 8px;
    border: 1px solid #475569; background: #0f172a; color: #f1f5f9;
  }
  select { flex: 1; min-width: 200px; }
  .btn { cursor: pointer; background: #2563eb; border-color: #2563eb; font-weight: 600; }
  .btn:hover { background: #1d4ed8; }

  .stats { display: grid; grid-template-columns: repeat(4, 1fr); gap: 12px; }
  .stat { background: #0f172a; border: 1px solid #334155; border-radius: 12px; padding: 14px 10px; text-align: center; }
  .stat .label { font-size: 12px; text-transform: uppercase; letter-spacing: 1px; color: #94a3b8; }
  .stat .value { font-size: 26px; font-weight: 700; margin-top: 4px; color: #38bdf8; }
  .stat.wpm .value { color: #a78bfa; }
  .stat.acc .value { color: #34d399; }
  .stat.prog .value { color: #fbbf24; }

  .progress { height: 8px; background: #0f172a; border-radius: 99px; overflow: hidden; margin-top: 14px; }
  .progress div { height: 100%; width: 0%; background: linear-gradient(90deg, #38bdf8, #34d399); transition: width 0.15s; }

  .target {
    background: #0f172a; border: 1px solid #334155; border-radius: 12px;
    padding: 18px; font-size: 24px; line-height: 1.9; text-align: center;
    word-wrap: break-word; white-space: pre-wrap; color: #cbd5e1;
  }
  .target .ok { color: #34d399; }
  .target .bad { color: #ffffff; background: #dc2626; border-radius: 3px; }
  .target .cur { border-bottom: 3px solid #fbbf24; color: #ffffff; }

  textarea {
    width: 100%; height: 110px; margin-top: 14px; font-size: 18px; padding: 12px;
    border-radius: 10px; border: 2px solid #475569; background: #f8fafc; color: #0f172a; resize: vertical;
  }
  textarea:focus { outline: none; border-color: #38bdf8; }
  textarea:disabled { background: #cbd5e1; }

  .result { display: none; text-align: center; border-color: #34d399; background: rgba(6, 78, 59, 0.9); }
  .result h3 { margin: 0 0 10px; font-size: 28px; color: #fde68a; }
  .result p { margin: 6px 0; font-size: 18px; }
  .result .btn { margin-top: 14px; background: #34d399; border-color: #34d399; color: #064e3b; }

  .info h2 { margin: 0 0 14px; font-size: 20px; color: #f8fafc; }
  .info h3 { margin: 18px 0 6px; font-size: 16px; color: #38bdf8; }
  .info p, .info li { color: #cbd5e1; line-height: 1.7; font-size: 15px; margin: 4px 0; }
  .info ul { padding-left: 20px; margin: 6px 0; }
  .formula {
    display: block; background: #0f172a; border-left: 4px solid #38bdf8; border-radius: 6px;
    padding: 10px 14px; margin: 8px 0; font-family: Consolas, Menlo, monospace; font-size: 14px; color: #f1f5f9;
  }
  .example { background: #0f172a; border: 1px dashed #475569; border-radius: 8px; padding: 12px 14px; margin-top: 10px; }

  footer { text-align: center; color: #64748b; font-size: 13px; margin-top: 10px; }

  @media (max-width: 600px) {
    .stats { grid-template-columns: repeat(2, 1fr); }
    header h1 { font-size: 22px; }
    .target { font-size: 20px; }
  }
</style>
</head>
<body>
<div class="wrap">

  <header>
    <h1>Bangla and English Typing Practice</h1>
    <p>Practice letters, build speed and track your accuracy</p>
  </header>

  <div class="card">
    <div class="controls">
      <label for="mode">Mode</label>
      <select id="mode">
        <option value="bangla_serial">Bangla 50 letters (Serial)</option>
        <option value="bangla_random">Bangla 50 letters (Random)</option>
        <option value="eng_serial">English A a - Z z (Serial)</option>
        <option value="eng_random">English A a - Z z (Random)</option>
      </select>
      <button class="btn" onclick="loadText()">Get new text</button>
    </div>
  </div>

  <div class="card">
    <div class="stats">
      <div class="stat"><div class="label">Time</div><div class="value"><span id="sec">0</span>s</div></div>
      <div class="stat wpm"><div class="label">WPM</div><div class="value" id="wpm">0</div></div>
      <div class="stat acc"><div class="label">Accuracy</div><div class="value"><span id="acc">100</span>%</div></div>
      <div class="stat prog"><div class="label">Progress</div><div class="value"><span id="prog">0</span>%</div></div>
    </div>
    <div class="progress"><div id="progBar"></div></div>
  </div>

  <div class="card">
    <div class="target" id="targetText"></div>
    <textarea id="typedBox" placeholder="Start typing here..." oninput="checkTyping()"></textarea>
  </div>

  <div class="card result" id="resultBox">
    <h3 id="resultTitle"></h3>
    <p id="resultScore"></p>
    <p id="resultTime"></p>
    <p id="resultWpm"></p>
    <p id="resultAcc"></p>
    <button class="btn" id="retryBtn" onclick="loadText()"></button>
  </div>

  <div class="card info">
    <h2>How your result is calculated</h2>

    <h3>Time</h3>
    <p>The timer starts when you type the first character and stops when you type the last character of the text.</p>

    <h3>WPM (Words Per Minute)</h3>
    <p>WPM shows your typing speed. By the standard rule, 5 correct characters (spaces included) count as 1 word.</p>
    <span class="formula">WPM = (Correct characters / 5) / Time in minutes</span>

    <h3>Accuracy</h3>
    <p>Accuracy shows how many of the characters you typed were correct.</p>
    <span class="formula">Accuracy = (Correct characters / Typed characters) x 100</span>

    <h3>Score</h3>
    <p>Score shows the correct characters out of all characters in the text. Spaces are counted too.</p>
    <span class="formula">Score = Correct characters / Total characters</span>
    <ul>
      <li>English A a - Z z: 52 letters + 51 spaces = 103 characters</li>
      <li>Bangla 50 letters: 50 letters + 49 spaces = 99 characters</li>
    </ul>

    <div class="example">
      <strong>Example:</strong> You type all 103 characters correctly in 169 seconds.<br>
      WPM = (103 / 5) / (169 / 60) = about 7<br>
      Accuracy = (103 / 103) x 100 = 100%<br>
      Score = 103 / 103
    </div>

    <h3>Colour guide</h3>
    <ul>
      <li><span style="color:#34d399">Green</span>: correct character</li>
      <li><span style="color:#f87171">Red</span>: wrong character (press Backspace to fix it)</li>
      <li><span style="color:#fbbf24">Yellow underline</span>: the next character to type</li>
    </ul>
  </div>

  <footer>Made with Java and HTML</footer>
</div>

<script>
  // Data generated by the Java program
  const BANGLA_LETTERS = __BANGLA__;
  const ENGLISH_LETTERS = __ENGLISH__;

  let targetChars = [];
  let startTime = null;
  let timerId = null;
  let finished = false;

  function shuffle(list) {
    const copy = list.slice();
    for (let i = copy.length - 1; i > 0; i--) {
      const j = Math.floor(Math.random() * (i + 1));
      const temp = copy[i];
      copy[i] = copy[j];
      copy[j] = temp;
    }
    return copy;
  }

  // Draw the target text: green = correct, red = wrong, underline = next character
  function renderTarget(typedChars) {
    let html = "";
    for (let i = 0; i < targetChars.length; i++) {
      let cls = "";
      if (i < typedChars.length) {
        cls = typedChars[i] === targetChars[i] ? "ok" : "bad";
      } else if (i === typedChars.length) {
        cls = "cur";
      }
      html += '<span class="' + cls + '">' + targetChars[i] + "</span>";
    }
    document.getElementById("targetText").innerHTML = html;
  }

  function updateProgress(typedLength) {
    const percent = Math.min(100, Math.round((typedLength / targetChars.length) * 100));
    document.getElementById("prog").innerText = percent;
    document.getElementById("progBar").style.width = percent + "%";
  }

  function loadText() {
    const mode = document.getElementById("mode").value;
    let letters;
    if (mode === "bangla_serial") letters = BANGLA_LETTERS;
    else if (mode === "bangla_random") letters = shuffle(BANGLA_LETTERS);
    else if (mode === "eng_serial") letters = ENGLISH_LETTERS;
    else letters = shuffle(ENGLISH_LETTERS);

    targetChars = Array.from(letters.join(" "));
    resetStats();
    renderTarget([]);
  }

  function resetStats() {
    clearInterval(timerId);
    timerId = null;
    startTime = null;
    finished = false;

    const box = document.getElementById("typedBox");
    box.value = "";
    box.disabled = false;
    box.focus();

    document.getElementById("sec").innerText = 0;
    document.getElementById("wpm").innerText = 0;
    document.getElementById("acc").innerText = 100;
    document.getElementById("resultBox").style.display = "none";
    updateProgress(0);
  }

  function countCorrect(typedChars) {
    let correct = 0;
    for (let i = 0; i < typedChars.length; i++) {
      if (typedChars[i] === targetChars[i]) correct++;
    }
    return correct;
  }

  function calculateResult(typedChars, seconds) {
    const correct = countCorrect(typedChars);
    const wpm = Math.round((correct / 5) / (seconds / 60));
    const accuracy = typedChars.length > 0 ? Math.round((correct / typedChars.length) * 100) : 100;
    document.getElementById("wpm").innerText = wpm;
    document.getElementById("acc").innerText = accuracy;
  }

  function checkTyping() {
    if (finished) return;

    const typedChars = Array.from(document.getElementById("typedBox").value);
    renderTarget(typedChars);
    updateProgress(typedChars.length);

    if (!startTime && typedChars.length > 0) {
      startTime = Date.now();
      timerId = setInterval(function () {
        const seconds = Math.floor((Date.now() - startTime) / 1000);
        document.getElementById("sec").innerText = seconds;
        calculateResult(Array.from(document.getElementById("typedBox").value), seconds);
      }, 1000);
    }
    const elapsed = startTime ? Math.max(1, Math.floor((Date.now() - startTime) / 1000)) : 1;
    calculateResult(typedChars, elapsed);

    // Finished when the whole target text has been typed
    if (typedChars.length >= targetChars.length) {
      finishTyping(typedChars);
    }
  }

  function finishTyping(typedChars) {
    finished = true;
    clearInterval(timerId);
    timerId = null;

    const seconds = Math.max(1, Math.round((Date.now() - startTime) / 1000));
    const total = targetChars.length;
    const correct = countCorrect(typedChars);
    const wpm = Math.round((correct / 5) / (seconds / 60));
    const accuracy = Math.round((correct / typedChars.length) * 100);

    document.getElementById("sec").innerText = seconds;
    document.getElementById("wpm").innerText = wpm;
    document.getElementById("acc").innerText = accuracy;
    document.getElementById("typedBox").disabled = true;

    const isBangla = document.getElementById("mode").value.indexOf("bangla") === 0;

    if (isBangla) {
      document.getElementById("resultTitle").innerText = "অভিনন্দন! 🎉";
      document.getElementById("resultScore").innerText = "আপনি সবগুলো বর্ণ টাইপ করা শেষ করেছেন! স্কোর: " + correct + "/" + total + " সঠিক";
      document.getElementById("resultTime").innerText = "সময়: " + seconds + " সেকেন্ড";
      document.getElementById("resultWpm").innerText = "WPM: " + wpm;
      document.getElementById("resultAcc").innerText = "Accuracy: " + accuracy + "%";
      document.getElementById("retryBtn").innerText = "আবার চেষ্টা করুন";
    } else {
      document.getElementById("resultTitle").innerText = "Congratulations! 🎉";
      document.getElementById("resultScore").innerText = "You finished all the letters! Score: " + correct + "/" + total + " correct";
      document.getElementById("resultTime").innerText = "Time: " + seconds + " seconds";
      document.getElementById("resultWpm").innerText = "WPM: " + wpm;
      document.getElementById("resultAcc").innerText = "Accuracy: " + accuracy + "%";
      document.getElementById("retryBtn").innerText = "Try again";
    }
    document.getElementById("resultBox").style.display = "block";
    document.getElementById("resultBox").scrollIntoView({ behavior: "smooth", block: "center" });
  }

  document.getElementById("mode").addEventListener("change", loadText);
  loadText();
</script>
</body>
</html>
""";
}