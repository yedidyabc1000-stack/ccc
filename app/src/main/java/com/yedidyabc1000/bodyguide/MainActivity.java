package com.yedidyabc1000.bodyguide;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.content.Context;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends Activity {
    private static final int NAVY = Color.rgb(22, 58, 83);
    private static final int BLUE = Color.rgb(43, 119, 165);
    private static final int TEAL = Color.rgb(22, 139, 128);
    private static final int BG = Color.rgb(243, 247, 250);
    private static final int TEXT = Color.rgb(39, 55, 68);
    private static final int MUTED = Color.rgb(93, 112, 126);
    private static final int WHITE = Color.WHITE;

    private LinearLayout root;
    private LinearLayout content;
    private TextView titleBar;
    private TextView footer;
    private ScrollView scroll;
    private ArrayList<Button> actionButtons = new ArrayList<Button>();
    private ArrayList<SystemInfo> systems = new ArrayList<SystemInfo>();
    private int systemIndex = -1;
    private int organIndex = -1;

    private static class SystemInfo {
        String name;
        String intro;
        ArrayList<OrganInfo> organs = new ArrayList<OrganInfo>();
        SystemInfo(String n, String i) { name = n; intro = i; }
    }

    private static class OrganInfo {
        String name, role, process, fact, art;
        OrganInfo(String n, String r, String p, String f, String a) {
            name = n; role = r; process = p; fact = f; art = a;
        }
    }

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
        buildData();
        createShell();
        render();
    }

    private void createShell() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        root.setBackgroundColor(BG);

        titleBar = new TextView(this);
        titleBar.setTextColor(WHITE);
        titleBar.setTextSize(18);
        titleBar.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        titleBar.setGravity(android.view.Gravity.CENTER_VERTICAL | android.view.Gravity.RIGHT);
        titleBar.setPadding(dp(16), dp(10), dp(16), dp(10));
        titleBar.setBackgroundColor(NAVY);
        root.addView(titleBar, new LinearLayout.LayoutParams(-1, dp(54)));

        scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setVerticalScrollBarEnabled(false);
        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(12), dp(12), dp(12), dp(14));
        content.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        scroll.addView(content, new ScrollView.LayoutParams(-1, -2));
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        footer = new TextView(this);
        footer.setTextColor(WHITE);
        footer.setTextSize(11);
        footer.setGravity(android.view.Gravity.CENTER);
        footer.setPadding(dp(6), dp(8), dp(6), dp(8));
        footer.setBackgroundColor(NAVY);
        root.addView(footer, new LinearLayout.LayoutParams(-1, -2));

        setContentView(root);
    }

    private int dp(float value) {
        return (int)(value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private GradientDrawable rounded(int color, int strokeColor) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(12));
        if (strokeColor != 0) d.setStroke(dp(1), strokeColor);
        return d;
    }

    private StateListDrawable buttonBackground() {
        StateListDrawable states = new StateListDrawable();
        GradientDrawable selected = rounded(Color.rgb(222, 243, 241), TEAL);
        selected.setStroke(dp(2), TEAL);
        states.addState(new int[]{android.R.attr.state_focused}, selected);
        states.addState(new int[]{android.R.attr.state_pressed}, rounded(Color.rgb(215, 235, 247), BLUE));
        states.addState(new int[]{}, rounded(WHITE, Color.rgb(218, 228, 235)));
        return states;
    }

    private TextView makeText(String text, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setGravity(android.view.Gravity.RIGHT);
        t.setTextDirection(View.TEXT_DIRECTION_RTL);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        t.setLineSpacing(dp(2), 1.0f);
        return t;
    }

    private LinearLayout makeCard() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(13), dp(12), dp(13), dp(12));
        card.setBackground(rounded(WHITE, Color.rgb(225, 233, 239)));
        return card;
    }

    private void addGap(int height) {
        View gap = new View(this);
        content.addView(gap, new LinearLayout.LayoutParams(1, dp(height)));
    }

    private void addTextCard(String heading, String body) {
        LinearLayout card = makeCard();
        TextView h = makeText(heading, 17, NAVY, true);
        TextView b = makeText(body, 14, TEXT, false);
        b.setPadding(0, dp(7), 0, 0);
        card.addView(h);
        card.addView(b);
        content.addView(card, new LinearLayout.LayoutParams(-1, -2));
        addGap(9);
    }

    private void addButton(String label, String sub, final Runnable action) {
        Button b = new Button(this);
        b.setAllCaps(false);
        b.setText(sub == null ? label : label + "\n" + sub);
        b.setTextColor(NAVY);
        b.setTextSize(sub == null ? 17 : 16);
        b.setGravity(android.view.Gravity.CENTER_VERTICAL | android.view.Gravity.RIGHT);
        b.setPadding(dp(16), dp(8), dp(16), dp(8));
        b.setMinHeight(dp(sub == null ? 54 : 66));
        b.setBackground(buttonBackground());
        b.setFocusable(true);
        b.setFocusableInTouchMode(true);
        b.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { action.run(); }
        });
        actionButtons.add(b);
        content.addView(b, new LinearLayout.LayoutParams(-1, -2));
        addGap(7);
    }

    private void render() {
        content.removeAllViews();
        actionButtons.clear();
        scroll.scrollTo(0, 0);

        if (systemIndex < 0) {
            titleBar.setText("מדריך גוף האדם");
            footer.setText("2/8 או חצים: מעבר  •  5/Enter: בחירה  •  חזרה: מסך קודם");
            renderHome();
        } else if (organIndex < 0) {
            SystemInfo s = systems.get(systemIndex);
            titleBar.setText("מערכת: " + s.name);
            footer.setText("בחר איבר  •  חזרה: לרשימת המערכות");
            renderSystem(s);
        } else {
            SystemInfo s = systems.get(systemIndex);
            OrganInfo o = s.organs.get(organIndex);
            titleBar.setText("האיבר: " + o.name);
            footer.setText("חזרה: לרשימת האיברים  •  ירוק/שיחה: לתפריט הראשי");
            renderOrgan(o);
        }

        if (!actionButtons.isEmpty()) {
            actionButtons.get(0).requestFocus();
        } else {
            content.setFocusableInTouchMode(true);
            content.requestFocus();
        }
    }

    private void renderHome() {
        addTextCard("לומדים להכיר את הגוף", "בחר מערכת בגוף האדם, המשך אל האיברים שבה, וקרא הסבר פשוט על התפקיד של כל איבר.");
        addTextCard("איך משתמשים?", "השתמש במקשי החצים או במקשים 2 ו־8 כדי לעבור בין האפשרויות. לחץ 5 או Enter כדי לפתוח אפשרות. מקש החזרה מחזיר שלב אחד לאחור.");
        addTextCard("על התוכן", "המדריך מציג מערכות ואיברים כלליים המשותפים לבני אדם. ההסברים מלווים באיורים לימודיים סכמטיים.");
        for (int i = 0; i < systems.size(); i++) {
            final int index = i;
            SystemInfo s = systems.get(i);
            addButton((i + 1) + ".  " + s.name, s.intro, new Runnable() {
                @Override public void run() { systemIndex = index; organIndex = -1; render(); }
            });
        }
    }

    private void renderSystem(SystemInfo s) {
        addTextCard(s.name, s.intro);
        addTextCard("האיברים במערכת", "בחר איבר כדי לראות איור, תפקיד והסבר על אופן פעולתו.");
        for (int i = 0; i < s.organs.size(); i++) {
            final int index = i;
            OrganInfo o = s.organs.get(i);
            addButton(o.name, o.role, new Runnable() {
                @Override public void run() { organIndex = index; render(); }
            });
        }
        addButton("חזרה למערכות", "בחירת מערכת אחרת", new Runnable() {
            @Override public void run() { systemIndex = -1; organIndex = -1; render(); }
        });
    }

    private void renderOrgan(OrganInfo o) {
        addTextCard(o.name, "איור לימודי סכמטי");
        OrganDrawing drawing = new OrganDrawing(this, o.art);
        drawing.setContentDescription("איור סכמטי של " + o.name);
        content.addView(drawing, new LinearLayout.LayoutParams(-1, dp(188)));
        addGap(10);
        addTextCard("מהו תפקידו?", o.role);
        addTextCard("איך הוא פועל?", o.process);
        addTextCard("ידעת?", o.fact);
        addButton("חזרה לאיברים", "בחירת איבר אחר במערכת " + systems.get(systemIndex).name, new Runnable() {
            @Override public void run() { organIndex = -1; render(); }
        });
    }

    @Override
    public void onBackPressed() {
        if (organIndex >= 0) {
            organIndex = -1;
            render();
        } else if (systemIndex >= 0) {
            systemIndex = -1;
            render();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_CALL) {
            systemIndex = -1;
            organIndex = -1;
            render();
            return true;
        }
        if (keyCode == KeyEvent.KEYCODE_2 || keyCode == KeyEvent.KEYCODE_DPAD_UP) {
            moveFocus(View.FOCUS_UP);
            return true;
        }
        if (keyCode == KeyEvent.KEYCODE_8 || keyCode == KeyEvent.KEYCODE_DPAD_DOWN) {
            moveFocus(View.FOCUS_DOWN);
            return true;
        }
        if (keyCode == KeyEvent.KEYCODE_5 || keyCode == KeyEvent.KEYCODE_DPAD_CENTER ||
                keyCode == KeyEvent.KEYCODE_ENTER || keyCode == KeyEvent.KEYCODE_NUMPAD_ENTER) {
            View focused = getCurrentFocus();
            if (focused != null) focused.performClick();
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    private void moveFocus(int direction) {
        View current = getCurrentFocus();
        View next = current == null ? null : current.focusSearch(direction);
        if (next != null) {
            next.requestFocus();
            return;
        }
        if (!actionButtons.isEmpty()) {
            if (direction == View.FOCUS_UP) actionButtons.get(actionButtons.size() - 1).requestFocus();
            else actionButtons.get(0).requestFocus();
        }
    }

    private void addSystem(String name, String intro, OrganInfo... organs) {
        SystemInfo s = new SystemInfo(name, intro);
        for (OrganInfo o : organs) s.organs.add(o);
        systems.add(s);
    }

    private OrganInfo organ(String name, String role, String process, String fact, String art) {
        return new OrganInfo(name, role, process, fact, art);
    }

    private void buildData() {
        addSystem("מערכת העצבים",
                "מערכת העצבים קולטת מידע מהסביבה ומהגוף, מעבדת אותו ומסייעת לגוף להגיב ולפעול בתיאום.",
                organ("המוח", "המוח הוא מרכז הבקרה והעיבוד של הגוף. הוא קשור לחשיבה, לזיכרון, לחושים, לתנועה ולוויסות פעולות רבות.",
                        "תאי עצב מעבירים ביניהם מסרים חשמליים וכימיים. אזורים שונים במוח משתתפים בפעולות שונות ומשתפים פעולה.",
                        "המוח מורכב מתאים רבים המקושרים זה לזה ברשת מסועפת.", "brain"),
                organ("חוט השדרה", "חוט השדרה הוא צרור עצבים מרכזי המחבר בין המוח לבין חלקים רבים בגוף.",
                        "מסרים עצביים עוברים בחוט השדרה לשני הכיוונים. הוא משתתף גם בתגובות מהירות הנקראות רפלקסים.",
                        "חוט השדרה מוגן בתוך תעלת החוליות של עמוד השדרה.", "spinal"),
                organ("עצבים", "העצבים מעבירים מידע בין המוח וחוט השדרה לבין איברי הגוף.",
                        "סיבים עצביים מוליכים מסרים. חלקם מעבירים מידע מן החושים אל מערכת העצבים המרכזית, ואחרים מעבירים הוראות לשרירים ולאיברים.",
                        "רשת העצבים מגיעה כמעט לכל אזור בגוף.", "nerves"));

        addSystem("מערכת הדם",
                "מערכת הדם מובילה חמצן וחומרי מזון לתאים ומסייעת בפינוי חומרים שאינם נחוצים.",
                organ("הלב", "הלב הוא שריר הפועל כמשאבה ומניע את הדם דרך כלי הדם.",
                        "חללי הלב מתמלאים בדם ומתכווצים בסדר מתואם. כך הדם מוזרם אל הריאות ואל שאר חלקי הגוף.",
                        "הלב פועם ברציפות גם בזמן שינה.", "heart"),
                organ("כלי הדם", "כלי הדם הם רשת צינורות המובילה דם לכל חלקי הגוף.",
                        "עורקים מובילים דם מן הלב, ורידים מחזירים דם אל הלב, ונימים זעירים מאפשרים חילוף חומרים עם התאים.",
                        "אורכם הכולל של כלי הדם בגוף גדול מאוד.", "vessels"),
                organ("הדם", "הדם מוביל חמצן, חומרי מזון וחומרים נוספים, ומשתתף בהגנה על הגוף.",
                        "תאי דם אדומים נושאים חמצן, תאי דם לבנים מסייעים בהגנה, וטסיות הדם משתתפות בעצירת דימום.",
                        "הדם מורכב מנוזל הנקרא פלזמה ומתאים ומרכיבים נוספים.", "blood"));

        addSystem("מערכת הנשימה",
                "מערכת הנשימה מאפשרת הכנסת חמצן לגוף והוצאת פחמן דו־חמצני שנוצר בתהליכי החיים.",
                organ("חלל האף", "חלל האף הוא אחד המעברים שדרכם נכנס האוויר, והוא מסייע לסנן, לחמם ולהרטיב אותו.",
                        "שערות זעירות וריר לוכדים חלקיקים, והריריות מחממות ומרטיבות את האוויר בדרכו פנימה.",
                        "אפשר לנשום גם דרך הפה, אך לאף יש תפקיד חשוב בהכנת האוויר.", "nose"),
                organ("קנה הנשימה", "קנה הנשימה מוביל אוויר מן הגרון אל הסמפונות שבריאות.",
                        "טבעות סחוס מסייעות לשמור על צינור האוויר פתוח, וריסים זעירים מסייעים להזיז לכלוך כלפי מעלה.",
                        "קנה הנשימה מתפצל לשני סמפונות ראשיים.", "trachea"),
                organ("הריאות", "הריאות הן איברי הנשימה המרכזיים. בהן מתבצע חילוף הגזים בין האוויר לבין הדם.",
                        "האוויר מגיע לנאדיות זעירות. דרך הדפנות הדקות שלהן חמצן עובר לדם ופחמן דו־חמצני עובר מן הדם אל האוויר.",
                        "בריאות יש מיליוני נאדיות זעירות המגדילות מאוד את שטח חילוף הגזים.", "lungs"),
                organ("הסרעפת", "הסרעפת היא שריר רחב המסייע לפעולת הנשימה.",
                        "כאשר הסרעפת מתכווצת היא יורדת ומגדילה את נפח בית החזה, וכך האוויר נכנס לריאות. בהרפיה האוויר יוצא.",
                        "הסרעפת מפרידה בין חלל החזה לחלל הבטן.", "diaphragm"));

        addSystem("מערכת העיכול",
                "מערכת העיכול מפרקת את המזון לחומרים קטנים שהגוף יכול לספוג ולהשתמש בהם.",
                organ("הפה", "הפה הוא תחילת מערכת העיכול. השיניים והלשון מסייעות לעבד את המזון.",
                        "השיניים חותכות וטוחנות את המזון, והרוק מרטיב אותו ומתחיל לפרק חלק מהמרכיבים שבו.",
                        "הלעיסה מקלה על המשך תהליך העיכול.", "mouth"),
                organ("הוושט", "הוושט הוא צינור שרירי המעביר מזון מן הפה אל הקיבה.",
                        "גלים מתואמים של התכווצות שרירים דוחפים את המזון לאורך הוושט.",
                        "התנועה הזו נקראת תנועה פריסטלטית.", "esophagus"),
                organ("הקיבה", "הקיבה היא איבר שרירי המאחסן מזון לזמן קצר ומערבב אותו עם מיצי עיכול.",
                        "שרירי הקיבה מערבלים את המזון. חומצה ואנזימים מסייעים בפירוקו, והוא ממשיך בהדרגה אל המעי הדק.",
                        "הקיבה יכולה לשנות את נפחה בהתאם לכמות המזון.", "stomach"),
                organ("המעי הדק", "המעי הדק הוא המקום העיקרי שבו מתבצעת ספיגת חומרי המזון אל הדם.",
                        "המזון המעוכל מתקדם לאורך המעי. סיסים זעירים בדופנותיו מגדילים את שטח הפנים ומסייעים לספיגה.",
                        "למרות שמו, המעי הדק ארוך מאוד.", "smallintestine"),
                organ("המעי הגס", "המעי הגס סופג מים ומלחים ומסייע ביצירת הצואה ובאגירתה עד לפינוי.",
                        "שאריות המזון עוברות במעי הגס, מים נספגים בחזרה לגוף, וחיידקי מעיים מסייעים בתהליכים שונים.",
                        "במעי הגס חיה אוכלוסייה גדולה של חיידקים מועילים.", "largeintestine"),
                organ("הכבד", "הכבד הוא איבר גדול בעל תפקידים רבים, ובהם עיבוד חומרי מזון, אגירת אנרגיה וייצור מרה.",
                        "הכבד מקבל דם ממערכת העיכול, מעבד חומרים שונים ומסייע בפירוק חומרים שהגוף אינו זקוק להם.",
                        "הכבד מסוגל לחדש חלק מרקמתו לאחר פגיעה.", "liver"),
                organ("הלבלב", "הלבלב מסייע לעיכול המזון ומייצר הורמונים המשתתפים בוויסות רמת הסוכר בדם.",
                        "הוא מפריש מיצי עיכול אל המעי הדק, וכן הורמונים כמו אינסולין וגלוקגון אל זרם הדם.",
                        "ללבלב יש גם תפקיד במערכת העיכול וגם תפקיד במערכת ההורמונלית.", "pancreas"));

        addSystem("מערכת השתן",
                "מערכת השתן מסננת את הדם, מסייעת בוויסות מאזן הנוזלים והמלחים ומפנה חומרי פסולת מומסים.",
                organ("הכליות", "הכליות מסננות את הדם ומסייעות לשמור על איזון מים, מלחים וחומרים שונים בגוף.",
                        "יחידות סינון זעירות בכליה מסננות את הדם, מחזירות לגוף חומרים נחוצים ומעבירות פסולת אל השתן.",
                        "לרוב בני האדם יש שתי כליות, אחת בכל צד של עמוד השדרה.", "kidneys"),
                organ("שלפוחית השתן", "שלפוחית השתן היא איבר שרירי המשמש לאגירת שתן עד לפינויו.",
                        "השתן מגיע מהכליות דרך צינורות השופכנים. כאשר השלפוחית מתמלאת, מערכת העצבים מסייעת בתיאום פעולת ההתרוקנות.",
                        "דופן השלפוחית יכולה להתרחב כדי להכיל כמויות משתנות של נוזל.", "bladder"));

        addSystem("מערכת השלד",
                "מערכת השלד מעניקה לגוף תמיכה וצורה, מגינה על איברים פנימיים ומסייעת לתנועה.",
                organ("הגולגולת", "הגולגולת היא מבנה עצמות המגן על המוח ותומך במבני הפנים.",
                        "עצמות הגולגולת מחוברות זו לזו במפרקים קבועים ברובם, ויוצרות מעטפת קשיחה סביב המוח.",
                        "עצמות הגולגולת כוללות עצמות רבות המחוברות בתפרים.", "skull"),
                organ("עמוד השדרה", "עמוד השדרה תומך בגוף, מאפשר תנועה ומגן על חוט השדרה.",
                        "חוליות מוערמות זו על גבי זו, וביניהן דיסקים גמישים המסייעים בבלימת זעזועים.",
                        "לעמוד השדרה יש עקומות טבעיות המסייעות בחלוקת עומסים.", "spine"),
                organ("כלוב הצלעות", "כלוב הצלעות מגן על איברים חשובים בחזה, ובהם הלב והריאות.",
                        "הצלעות מחוברות מאחור לחוליות ובחלקן הקדמי לעצם החזה באמצעות סחוס.",
                        "תנועת הצלעות משתתפת בהרחבת בית החזה בזמן נשימה.", "ribs"),
                organ("עצמות הגפיים", "עצמות הידיים והרגליים מעניקות תמיכה ומשמשות מנוף לתנועה.",
                        "העצמות מתחברות זו לזו במפרקים, והשרירים שמחוברים אליהן מניעים אותן.",
                        "עצם הירך היא העצם הארוכה והחזקה ביותר בגוף.", "bone"),
                organ("מפרקים", "מפרקים הם אזורי חיבור בין עצמות, והם מאפשרים תנועה או מספקים יציבות.",
                        "במפרקים ניידים, סחוס ונוזל מפרקי מפחיתים חיכוך ומאפשרים תנועה חלקה.",
                        "יש מפרקים בעלי טווח תנועה רחב ויש מפרקים שכמעט אינם נעים.", "joint"));

        addSystem("מערכת השרירים",
                "השרירים מאפשרים תנועה, שומרים על יציבה ומייצרים חום.",
                organ("שרירי השלד", "שרירי השלד מחוברים לעצמות ומאפשרים תנועות רצוניות כמו הליכה, הרמה ואחיזה.",
                        "כאשר סיבי השריר מתכווצים הם מושכים את העצמות דרך הגידים. פעולת שרירים מתואמת יוצרת תנועה.",
                        "שריר פועל בדרך כלל יחד עם שריר נוסף המבצע פעולה הפוכה.", "muscle"),
                organ("שריר חלק", "שריר חלק נמצא בדפנות של איברים פנימיים וכלי דם ומבצע פעולות שאינן רצוניות.",
                        "התכווצות והרפיה של השריר החלק מסייעות, למשל, בהנעת מזון במערכת העיכול ובוויסות קוטר כלי הדם.",
                        "שריר חלק פועל גם כאשר איננו חושבים עליו.", "smooth"),
                organ("שריר הלב", "שריר הלב הוא רקמת שריר מיוחדת שמבצעת את פעימות הלב.",
                        "תאי שריר הלב מתכווצים בתיאום ומזרימים דם. מערכת חשמלית פנימית מסייעת לקבוע את קצב הפעימה.",
                        "שריר הלב בנוי לפעול ברציפות לאורך שנים.", "heart"));

        addSystem("העור והכיסוי החיצוני",
                "העור מכסה את הגוף, מסייע להגן עליו, לווסת את חומו ולקלוט מידע מן הסביבה.",
                organ("העור", "העור הוא מעטפת ההגנה החיצונית של הגוף ומחסום חשוב בפני הסביבה.",
                        "שכבות העור כוללות תאים, כלי דם, עצבים ובלוטות. הזעה והתרחבות כלי דם מסייעות בוויסות חום הגוף.",
                        "העור הוא איבר גדול במיוחד מבחינת שטח הפנים שלו.", "skin"),
                organ("השיער", "השיער מסייע בהגנה ובשמירה על חום באזורים מסוימים, וגם משתתף בתחושת המגע.",
                        "השיער צומח מתוך זקיקים בעור. חלקו הגלוי בנוי בעיקר מחומר בשם קרטין.",
                        "קצב צמיחת השיער משתנה בין אנשים ובין אזורי הגוף.", "hair"),
                organ("הציפורניים", "הציפורניים מגינות על קצות האצבעות ומסייעות בפעולות עדינות כמו אחיזה והרמה.",
                        "הן בנויות מתאים שהתקשו ומכילים קרטין, וצומחות מאזור בסיס הציפורן.",
                        "ציפורני הידיים נוטות לצמוח מהר יותר מציפורני הרגליים.", "nail"));

        addSystem("המערכת ההורמונלית",
                "המערכת ההורמונלית מורכבת מבלוטות המפרישות הורמונים, המעבירים מסרים ומשפיעים על פעולות רבות בגוף.",
                organ("בלוטת יותרת המוח", "בלוטה קטנה בבסיס המוח שמפרישה הורמונים ומשפיעה על פעילותן של בלוטות אחרות.",
                        "הורמונים מבלוטה זו מועברים בדם ומשתתפים בבקרה על תהליכים שונים בגוף.",
                        "למרות גודלה הקטן, יש לה תפקיד מרכזי בתיאום הורמונלי.", "pituitary"),
                organ("בלוטת התריס", "בלוטת התריס נמצאת בחלק הקדמי של הצוואר ומייצרת הורמונים המשפיעים על קצב חילוף החומרים.",
                        "הורמוני התריס מועברים בדם ומשפיעים על שימוש באנרגיה, על חום הגוף ועל פעולות נוספות.",
                        "צורת הבלוטה מזכירה פרפר.", "thyroid"),
                organ("בלוטות יותרת הכליה", "בלוטות אלה נמצאות מעל הכליות ומפרישות הורמונים המשתתפים בתגובת הגוף למצבים שונים.",
                        "ההורמונים שהן מפרישות משתתפים בוויסות לחץ הדם, מאזן המלחים ותגובה למצבי מאמץ.",
                        "יש בלוטת יותרת כליה אחת מעל כל כליה.", "adrenal"));
    }

    private static class OrganDrawing extends View {
        private final String type;
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF r = new RectF();

        OrganDrawing(Context c, String t) {
            super(c);
            type = t;
            setBackgroundColor(BG);
        }

        private void fill(Canvas c, int color) {
            p.setColor(color);
            p.setStyle(Paint.Style.FILL);
            p.setStrokeWidth(1);
        }

        private void line(Canvas c, int color, float width) {
            p.setColor(color);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(width);
            p.setStrokeCap(Paint.Cap.ROUND);
            p.setStrokeJoin(Paint.Join.ROUND);
        }

        // RectF overloads are available on API 19 (Android 4.4).
        private void roundRect(Canvas c, float left, float top, float right, float bottom,
                               float rx, float ry, Paint paint) {
            r.set(left, top, right, bottom);
            c.drawRoundRect(r, rx, ry, paint);
        }

        private void oval(Canvas c, float left, float top, float right, float bottom, Paint paint) {
            r.set(left, top, right, bottom);
            c.drawOval(r, paint);
        }

        private void arc(Canvas c, float left, float top, float right, float bottom,
                         float start, float sweep, boolean useCenter, Paint paint) {
            r.set(left, top, right, bottom);
            c.drawArc(r, start, sweep, useCenter, paint);
        }

        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float w = getWidth(), h = getHeight();
            canvas.drawColor(Color.rgb(232, 242, 247));
            canvas.save();
            canvas.translate(w / 2f, h / 2f);
            float s = Math.min(w / 280f, h / 170f);
            canvas.scale(s, s);
            drawOrgan(canvas);
            canvas.restore();
        }

        private void drawOrgan(Canvas c) {
            int coral = Color.rgb(222, 112, 104);
            int red = Color.rgb(196, 70, 75);
            int pink = Color.rgb(240, 169, 164);
            int blue = Color.rgb(85, 153, 190);
            int dark = Color.rgb(42, 91, 119);
            int gold = Color.rgb(224, 171, 74);
            int green = Color.rgb(86, 155, 125);
            int pale = Color.rgb(255, 224, 207);
            Path path = new Path();

            if ("brain".equals(type)) {
                fill(c, pink);
                c.drawCircle(-42, -10, 34, p); c.drawCircle(-17, -29, 35, p);
                c.drawCircle(17, -29, 35, p); c.drawCircle(42, -8, 32, p);
                c.drawCircle(-28, 16, 28, p); c.drawCircle(25, 16, 29, p);
                fill(c, coral); roundRect(c, -12, 10, 12, 55, 9, 9, p);
                line(c, red, 3);
                arc(c, -69,-48,-8,35,30,250,false,p);
                arc(c, 8,-50,69,35,-70,250,false,p);
                c.drawLine(0,-47,0,18,p);
            } else if ("heart".equals(type)) {
                path.moveTo(0, 48); path.cubicTo(-18, 27, -63, -5, -52, -38);
                path.cubicTo(-42, -69, -8, -67, 0, -39);
                path.cubicTo(15, -71, 50, -60, 53, -31);
                path.cubicTo(58, -2, 22, 31, 0, 48); path.close();
                fill(c, red); c.drawPath(path,p);
                line(c, Color.rgb(255,235,225), 4);
                c.drawLine(-4,-15,12,0,p); c.drawLine(12,0,1,14,p);
                fill(c, blue); roundRect(c, -9,-76,8,-43,5,5,p);
                fill(c, coral); roundRect(c, 23,-74,39,-40,5,5,p);
            } else if ("lungs".equals(type) || "nose".equals(type) || "trachea".equals(type) || "esophagus".equals(type)) {
                fill(c, blue); roundRect(c, -9,-75,9,5,7,7,p);
                line(c, dark, 3); for(int y=-58;y<0;y+=12)c.drawLine(-8,y,8,y,p);
                fill(c, pink);
                Path left=new Path(); left.moveTo(-8,-3); left.cubicTo(-72,-33,-79,65,-39,69); left.cubicTo(-13,69,-12,26,-8,-3); left.close();
                Path right=new Path(); right.moveTo(8,-3); right.cubicTo(72,-33,79,65,39,69); right.cubicTo(13,69,12,26,8,-3); right.close();
                if ("lungs".equals(type)) { c.drawPath(left,p); c.drawPath(right,p); }
                else if ("nose".equals(type)) { fill(c, coral); oval(c, -30,-18,30,48,p); fill(c,pink); c.drawCircle(-12,22,5,p); c.drawCircle(12,22,5,p); }
                else if ("trachea".equals(type) || "esophagus".equals(type)) { fill(c,pink); roundRect(c, -14,-68,14,72,13,13,p); line(c,coral,3); for(int y=-55;y<60;y+=13)c.drawLine(-12,y,12,y,p); }
                if ("lungs".equals(type)) { line(c,red,4); c.drawLine(0,-15,-35,20,p); c.drawLine(0,-15,35,20,p); }
            } else if ("stomach".equals(type)) {
                fill(c,pink);
                path.moveTo(-13,-66); path.cubicTo(8,-68,17,-50,13,-27); path.cubicTo(8,-5,52,-2,44,35);
                path.cubicTo(37,70,-28,75,-48,36); path.cubicTo(-63,4,-25,-9,-22,-37);
                path.cubicTo(-20,-53,-28,-64,-13,-66); path.close(); c.drawPath(path,p);
                line(c,coral,4); arc(c, -43,-23,39,56,5,145,false,p);
            } else if ("smallintestine".equals(type) || "largeintestine".equals(type)) {
                fill(c,pink); roundRect(c, -58,-66,58,66,24,24,p);
                line(c,coral,8);
                if ("largeintestine".equals(type)) {
                    roundRect(c, -48,-54,48,54,20,20,p);
                    line(c,red,10); c.drawLine(-36,-36,36,-36,p); c.drawLine(-36,0,36,0,p); c.drawLine(-36,36,36,36,p);
                } else {
                    path.moveTo(-34,-38); path.cubicTo(46,-45,-46,-17,33,-8); path.cubicTo(49,8,-41,13,27,23); path.cubicTo(40,37,-24,44,-24,32);
                    c.drawPath(path,p);
                }
            } else if ("kidneys".equals(type)) {
                fill(c,red); oval(c, -75,-48,-15,48,p); oval(c, 15,-48,75,48,p);
                fill(c,Color.rgb(232,242,247)); oval(c, -39,-17,-16,17,p); oval(c, 16,-17,39,17,p);
                fill(c,gold); roundRect(c, -8,0,0,78,4,4,p); roundRect(c, 2,0,10,78,4,4,p);
            } else if ("bone".equals(type) || "skull".equals(type) || "spine".equals(type) || "ribs".equals(type) || "joint".equals(type)) {
                fill(c,Color.rgb(242,226,190));
                if ("skull".equals(type)) {
                    oval(c, -52,-63,52,37,p); roundRect(c, -30,16,30,61,12,12,p);
                    fill(c,BLUE); c.drawCircle(-20,-6,9,p); c.drawCircle(20,-6,9,p);
                } else if ("spine".equals(type)) {
                    for(int y=-72;y<67;y+=19){ roundRect(c, -19,y,19,y+14,5,5,p); }
                    fill(c,gold); roundRect(c, -6,-78,6,78,4,4,p);
                } else if ("ribs".equals(type)) {
                    fill(c,gold); roundRect(c, -7,-67,7,68,5,5,p);
                    line(c,Color.rgb(242,226,190),8);
                    for(int y=-45;y<=40;y+=22){ arc(c, -72,y-22,0,y+20,270,180,false,p); arc(c, 0,y-22,72,y+20,90,180,false,p); }
                } else if ("joint".equals(type)) {
                    roundRect(c, -64,-60,-12,57,20,20,p); roundRect(c, 12,-57,64,60,20,20,p);
                    fill(c,blue); roundRect(c, -17,-30,17,30,10,10,p);
                } else {
                    c.save(); c.rotate(-25);
                    roundRect(c, -18,-68,18,68,16,16,p); c.drawCircle(0,-63,25,p); c.drawCircle(0,63,25,p);
                    c.restore();
                }
            } else if ("muscle".equals(type) || "smooth".equals(type) || "adrenal".equals(type) || "pituitary".equals(type) || "thyroid".equals(type) || "pancreas".equals(type)) {
                fill(c,coral);
                if ("muscle".equals(type)) {
                    path.moveTo(-67,0); path.cubicTo(-40,-53,40,-53,67,0); path.cubicTo(40,53,-40,53,-67,0); path.close(); c.drawPath(path,p);
                    line(c,red,3); for(int x=-45;x<=45;x+=15)c.drawLine(x,-27,x,27,p);
                } else if ("smooth".equals(type)) {
                    for(int i=0;i<5;i++){ c.save(); c.rotate(i*18-36); oval(c, -56,-8,56,8,p); c.restore(); }
                } else if ("pancreas".equals(type)) {
                    path.moveTo(-72,10); path.cubicTo(-38,-30,8,-18,37,-30); path.cubicTo(63,-38,75,-9,55,8); path.cubicTo(17,38,-34,29,-72,10); path.close(); c.drawPath(path,p);
                } else if ("thyroid".equals(type)) {
                    oval(c, -56,-40,-5,40,p); oval(c, 5,-40,56,40,p); fill(c,gold); roundRect(c, -15,-12,15,12,8,8,p);
                } else if ("adrenal".equals(type)) {
                    fill(c,gold); oval(c, -68,-20,-8,45,p); oval(c, 8,-20,68,45,p);
                    path.moveTo(-72,-17); path.lineTo(-38,-56); path.lineTo(-4,-17); path.close(); c.drawPath(path,p);
                    path.reset(); path.moveTo(4,-17); path.lineTo(38,-56); path.lineTo(72,-17); path.close(); c.drawPath(path,p);
                } else {
                    fill(c,gold); oval(c, -29,-28,29,28,p); fill(c,blue); roundRect(c, -8,12,8,58,6,6,p);
                }
            } else if ("spinal".equals(type) || "nerves".equals(type)) {
                line(c, dark, 7);
                if ("spinal".equals(type)) {
                    c.drawLine(0,-75,0,75,p);
                    line(c, blue, 3);
                    for (int y=-58; y<=58; y+=20) {
                        c.drawLine(0,y,-39,y-12,p);
                        c.drawLine(0,y,39,y-12,p);
                    }
                } else {
                    c.drawLine(0,0,0,-62,p);
                    c.drawLine(0,-20,-48,-62,p);
                    c.drawLine(0,-2,49,-48,p);
                    c.drawLine(0,18,-58,55,p);
                    c.drawLine(0,28,58,61,p);
                    c.drawLine(-48,-62,-65,-72,p);
                    c.drawLine(49,-48,67,-65,p);
                    c.drawLine(-58,55,-72,70,p);
                }
                fill(c, gold); c.drawCircle(0,-70,7,p); c.drawCircle(0,0,8,p);
            } else if ("liver".equals(type)) {
                fill(c, Color.rgb(151, 83, 64));
                path.moveTo(-76,-7); path.cubicTo(-58,-54,7,-61,72,-36);
                path.cubicTo(87,-29,69,31,42,42); path.cubicTo(6,55,-54,38,-76,-7);
                path.close(); c.drawPath(path,p);
                fill(c, coral); roundRect(c, -3,4,10,34,5,5,p);
            } else if ("skin".equals(type) || "hair".equals(type) || "nail".equals(type)) {
                fill(c,pale); roundRect(c, -80,-38,80,48,15,15,p);
                fill(c,coral); c.drawRect(-80,-38,80,-13,p);
                fill(c,gold); c.drawRect(-80,-13,80,13,p);
                fill(c,Color.rgb(226,190,132)); c.drawRect(-80,13,80,48,p);
                if ("hair".equals(type)) {
                    fill(c,dark); roundRect(c, -8,-78,8,12,7,7,p); c.drawCircle(0,-68,11,p);
                } else if ("nail".equals(type)) {
                    fill(c,Color.rgb(250,219,202)); roundRect(c, -35,-73,35,37,22,22,p);
                }
            } else if ("blood".equals(type) || "vessels".equals(type)) {
                line(c,red,15); Path vessel=new Path(); vessel.moveTo(-82,-25); vessel.cubicTo(-30,-65,10,60,80,15); c.drawPath(vessel,p);
                line(c,blue,9); Path v2=new Path(); v2.moveTo(-80,39); v2.cubicTo(-20,3,25,-49,80,-37); c.drawPath(v2,p);
                if ("blood".equals(type)) {
                    fill(c,red); oval(c, -25,-28,25,28,p); fill(c,blue); c.drawCircle(45,20,11,p); fill(c,gold); c.drawCircle(-52,23,7,p);
                }
            } else if ("bladder".equals(type)) {
                fill(c,pink); oval(c, -43,-36,43,54,p); fill(c,coral); roundRect(c, -12,-70,12,-30,6,6,p);
                line(c,red,4); arc(c, -33,-17,33,40,15,150,false,p);
            } else if ("diaphragm".equals(type)) {
                fill(c,coral); path.moveTo(-83,25); path.cubicTo(-55,-46,55,-46,83,25); path.cubicTo(40,56,-40,56,-83,25); path.close(); c.drawPath(path,p);
                line(c,red,3); arc(c, -70,-8,70,53,0,180,false,p);
            } else if ("nose".equals(type) || "mouth".equals(type)) {
                fill(c,pink); oval(c, -48,-48,48,48,p);
                if ("mouth".equals(type)) { fill(c,red); roundRect(c, -38,-9,38,13,12,12,p); line(c,WHITE,3); c.drawLine(-29,0,29,0,p); }
            } else {
                fill(c,blue); c.drawCircle(0,0,49,p); fill(c,WHITE); c.drawCircle(0,0,24,p);
            }
        }
    }
}
