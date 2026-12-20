package com.yedidyabc1000.bodyguide;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Canvas;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.AsyncTask;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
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
        addTextCard(o.name, "תצלום אנטומי ומידע מורחב");
        addPhotoCard(o);
        addTextCard("מהו תפקידו?", o.role);
        addTextCard("איך הוא פועל?", o.process);
        addTextCard("מבנה ומיקום", detailFor(o.art));
        addTextCard("תפקידים וקשרים נוספים", extraFor(o.art));
        addTextCard("ידעת?", o.fact);
        addButton("חזרה לאיברים", "בחירת איבר אחר במערכת " + systems.get(systemIndex).name, new Runnable() {
            @Override public void run() { organIndex = -1; render(); }
        });
    }

    private static class PhotoInfo {
        String fileName, author, license, pageUrl, note;
        PhotoInfo(String f, String a, String l, String page, String n) {
            fileName = f; author = a; license = l; pageUrl = page; note = n;
        }
        String imageUrl() {
            return "https://commons.wikimedia.org/wiki/Special:FilePath/" +
                    Uri.encode(fileName.replace(" ", "_"));
        }
        String credit() {
            return "צילום: " + author + "  •  " + license + "\\n" + note +
                    "\\nמקור ורישיון: לחיצה על הקרדיט";
        }
    }

    private PhotoInfo photoFor(String art) {
        if ("brain".equals(art))
            return new PhotoInfo("Human Brain.jpg", "Suseno", "נחלת הכלל (Public Domain)",
                    "https://commons.wikimedia.org/wiki/File:Human_Brain.jpg",
                    "תצלום דגימה אנטומית של מוח אנושי.");
        if ("spinal".equals(art) || "nerves".equals(art))
            return new PhotoInfo("Human brain and spinal cord.jpg", "Z22", "CC BY-SA 4.0",
                    "https://commons.wikimedia.org/wiki/File:Human_brain_and_spinal_cord.jpg",
                    "תצלום דגימה אנטומית של המוח וחוט השדרה.");
        if ("heart".equals(art) || "vessels".equals(art))
            return new PhotoInfo("Heart dissection.jpg", "Anatomist90", "CC BY-SA 3.0",
                    "https://commons.wikimedia.org/wiki/File:Heart_dissection.jpg",
                    "תצלום של לב בדיסקציה אנטומית; כלי דם סמוכים נראים באזור.");
        if ("blood".equals(art))
            return new PhotoInfo("Human Blood Smear.png", "DocImages", "CC0 1.0",
                    "https://commons.wikimedia.org/wiki/File:Human_Blood_Smear.png",
                    "תצלום מיקרוסקופי של משטח דם.");
        if ("lungs".equals(art) || "diaphragm".equals(art))
            return new PhotoInfo("Human left lung.jpg", "Anatomist90", "CC BY-SA 3.0",
                    "https://commons.wikimedia.org/wiki/File:Human_left_lung.jpg",
                    "תצלום של דגימת ריאה אנושית; בתצוגת הסרעפת זהו צילום להמחשת אזור הנשימה ולא צילום מבודד של הסרעפת.");
        if ("trachea".equals(art))
            return new PhotoInfo("Trachea.jpg", "Anatomist90", "CC BY-SA 3.0",
                    "https://commons.wikimedia.org/wiki/File:Trachea.jpg",
                    "תצלום דגימה אנטומית של קנה הנשימה.");
        if ("nose".equals(art))
            return new PhotoInfo("Nose of a male Human.jpg", "Zeta Puppis (Naos)", "CC0 1.0",
                    "https://commons.wikimedia.org/wiki/File:Nose_of_a_male_Human.jpg",
                    "תצלום חיצוני של האף; אינו מציג את חלל האף מבפנים.");
        if ("mouth".equals(art))
            return new PhotoInfo("Detailed view of the inside of the human mouth.jpg", "JonaLane", "CC0 1.0",
                    "https://commons.wikimedia.org/wiki/File:Detailed_view_of_the_inside_of_the_human_mouth.jpg",
                    "תצלום של חלל הפה.");
        if ("esophagus".equals(art))
            return new PhotoInfo("Stomach.jpg", "Anatomist90", "CC BY-SA 3.0",
                    "https://commons.wikimedia.org/wiki/File:Stomach.jpg",
                    "תצלום דגימה של אזור הקיבה; אינו תצלום מבודד של הוושט.");
        if ("stomach".equals(art))
            return new PhotoInfo("Stomach dissection highlighting pyloric antrum.jpg", "Anatomist90", "CC BY-SA 3.0",
                    "https://commons.wikimedia.org/wiki/File:Stomach_dissection_highlighting_pyloric_antrum.jpg",
                    "תצלום דגימה אנטומית של הקיבה.");
        if ("smallintestine".equals(art) || "largeintestine".equals(art))
            return new PhotoInfo("Small intestine.jpg", "Anatomist90", "CC BY-SA 3.0",
                    "https://commons.wikimedia.org/wiki/File:Small_intestine.jpg",
                    "תצלום דגימה של המעי; משמש להמחשת רקמת המעי ולא לזיהוי כל חלקיו.");
        if ("liver".equals(art))
            return new PhotoInfo("Liver&milt samples.jpg", "Miroslav.vajdic", "CC0 1.0",
                    "https://commons.wikimedia.org/wiki/File:Liver%26milt_samples.jpg",
                    "תצלום דגימות אנטומיות של הכבד והטחול.");
        if ("pancreas".equals(art))
            return new PhotoInfo("Pancreas 1.jpg", "Anatomist90", "CC BY-SA 3.0",
                    "https://commons.wikimedia.org/wiki/File:Pancreas_1.jpg",
                    "תצלום דגימה אנטומית של הלבלב.");
        if ("kidneys".equals(art))
            return new PhotoInfo("Kidneys.jpg", "Anatomist90", "CC BY-SA 3.0",
                    "https://commons.wikimedia.org/wiki/File:Kidneys.jpg",
                    "תצלום דגימות אנטומיות של כליות.");
        if ("bladder".equals(art))
            return new PhotoInfo("Bladder.jpg", "Anatomist90", "CC BY-SA 3.0",
                    "https://commons.wikimedia.org/wiki/File:Bladder.jpg",
                    "תצלום הכנה אנטומית של שלפוחית השתן.");
        if ("skull".equals(art) || "spine".equals(art) || "ribs".equals(art) ||
                "bone".equals(art) || "joint".equals(art))
            return new PhotoInfo("Human skeleton (Rockefeller Museum).jpg", "Davidbena", "CC BY-SA 4.0",
                    "https://commons.wikimedia.org/wiki/File:Human_skeleton_(Rockefeller_Museum).jpg",
                    "תצלום של שלד לימודי במוזיאון; זהו שלד מוצג ולא צילום של איבר מבודד.");
        if ("muscle".equals(art) || "smooth".equals(art))
            return new PhotoInfo("Human muscles.jpg", "Tiia Monto", "CC BY-SA 4.0",
                    "https://commons.wikimedia.org/wiki/File:Human_muscles.jpg",
                    "תצלום של מודל אנטומי תלת־ממדי של השרירים, ולא דגימת רקמת שריר.");
        if ("skin".equals(art) || "hair".equals(art) || "nail".equals(art))
            return new PhotoInfo("The Human Skin Model.jpg", "Edeh Sophia", "CC0 1.0",
                    "https://commons.wikimedia.org/wiki/File:The_Human_Skin_Model.jpg",
                    "תצלום של מודל לימודי של שכבות העור.");
        if ("pituitary".equals(art))
            return new PhotoInfo("Human Brain.jpg", "Suseno", "נחלת הכלל (Public Domain)",
                    "https://commons.wikimedia.org/wiki/File:Human_Brain.jpg",
                    "תצלום מוח אנושי; בלוטת יותרת המוח עצמה אינה נראית בתצלום זה.");
        if ("thyroid".equals(art))
            return new PhotoInfo("Thyroid gland.jpg", "Anatomist90", "CC BY-SA 3.0",
                    "https://commons.wikimedia.org/wiki/File:Thyroid_gland.jpg",
                    "תצלום דגימה אנטומית של בלוטת התריס.");
        if ("adrenal".equals(art))
            return new PhotoInfo("Adrenal glands.jpg", "Mikael Häggström", "CC0 1.0",
                    "https://commons.wikimedia.org/wiki/File:Adrenal_glands.jpg",
                    "תצלום דגימות של בלוטות יותרת הכליה.");
        return null;
    }

    private void addPhotoCard(final OrganInfo o) {
        final PhotoInfo photo = photoFor(o.art);
        LinearLayout card = makeCard();
        final ImageView image = new ImageView(this);
        image.setScaleType(ImageView.ScaleType.FIT_CENTER);
        image.setBackgroundColor(Color.rgb(235, 241, 245));
        image.setContentDescription("תצלום אנטומי הקשור ל" + o.name);
        card.addView(image, new LinearLayout.LayoutParams(-1, dp(205)));

        final TextView status = makeText("טוען תצלום... בחיבור הראשון נדרשת גישה לאינטרנט.", 12, MUTED, false);
        status.setPadding(0, dp(7), 0, dp(5));
        card.addView(status);

        if (photo == null) {
            status.setText("לא נמצא במאגר כרגע תצלום מתאים ברישיון פתוח. לא מוצג איור חלופי.");
        } else {
            final TextView credit = makeText(photo.credit(), 11, MUTED, false);
            credit.setPadding(0, dp(5), 0, 0);
            credit.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    try {
                        startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(photo.pageUrl)));
                    } catch (Exception ignored) { }
                }
            });
            credit.setFocusable(true);
            card.addView(credit);

            final File folder = new File(getCacheDir(), "commons_photos");
            if (!folder.exists()) folder.mkdirs();
            final File cached = new File(folder, photo.fileName.replaceAll("[^A-Za-z0-9._-]", "_") + ".jpg");
            if (cached.exists() && cached.length() > 0) {
                Bitmap bitmap = BitmapFactory.decodeFile(cached.getAbsolutePath());
                if (bitmap != null) {
                    image.setImageBitmap(bitmap);
                    status.setText("תצלום שמור במכשיר.");
                } else {
                    cached.delete();
                    loadPhoto(photo, cached, image, status);
                }
            } else {
                loadPhoto(photo, cached, image, status);
            }
        }

        content.addView(card, new LinearLayout.LayoutParams(-1, -2));
        addGap(10);
    }

    private void loadPhoto(final PhotoInfo photo, final File target,
                           final ImageView image, final TextView status) {
        new AsyncTask<Void, Void, Bitmap>() {
            private String error = null;
            @Override protected Bitmap doInBackground(Void... ignored) {
                HttpURLConnection connection = null;
                InputStream input = null;
                FileOutputStream output = null;
                try {
                    URL url = new URL(photo.imageUrl());
                    connection = (HttpURLConnection) url.openConnection();
                    connection.setConnectTimeout(15000);
                    connection.setReadTimeout(20000);
                    connection.setInstanceFollowRedirects(true);
                    connection.setRequestProperty("User-Agent", "BodyGuideAndroid/1.1 (educational app)");
                    connection.connect();
                    int code = connection.getResponseCode();
                    if (code < 200 || code >= 300) throw new Exception("HTTP " + code);
                    input = connection.getInputStream();
                    output = new FileOutputStream(target);
                    byte[] buffer = new byte[8192];
                    int count;
                    while ((count = input.read(buffer)) != -1) output.write(buffer, 0, count);
                    output.flush();
                    Bitmap bitmap = BitmapFactory.decodeFile(target.getAbsolutePath());
                    if (bitmap == null) throw new Exception("פורמט תמונה לא מזוהה");
                    return bitmap;
                } catch (Exception e) {
                    error = e.getMessage();
                    if (target.exists()) target.delete();
                    return null;
                } finally {
                    try { if (input != null) input.close(); } catch (Exception ignored2) { }
                    try { if (output != null) output.close(); } catch (Exception ignored2) { }
                    if (connection != null) connection.disconnect();
                }
            }
            @Override protected void onPostExecute(Bitmap bitmap) {
                if (bitmap != null) {
                    image.setImageBitmap(bitmap);
                    status.setText("התצלום נשמר במטמון המכשיר.\nאפשר ללחוץ על פרטי המקור והרישיון.");
                } else {
                    status.setText("לא ניתן לטעון את התצלום כעת. בדוק חיבור לאינטרנט ופתח שוב את האיבר.");
                }
            }
        }.executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR);
    }

    private String detailFor(String art) {
        if ("brain".equals(art)) return "המוח נמצא בתוך חלל הגולגולת ומוקף בקרומים ובנוזל המסייעים בהגנה עליו. הוא כולל בין השאר את שתי ההמיספרות, המוחון וגזע המוח. אזורים שונים משתתפים בעיבוד מידע, בתכנון תנועה, בזיכרון, בלמידה ובוויסות פעולות הגוף.";
        if ("spinal".equals(art)) return "חוט השדרה עובר בתוך התעלה שבמרכז עמוד השדרה. הוא מחובר לגזע המוח ומורכב ממסילות עצביות המעבירות מסרים בין המוח לגוף. ממנו יוצאים עצבים המעבירים מידע לאזורים שונים.";
        if ("nerves".equals(art)) return "עצב בנוי מצרורות של סיבי עצב, שהם שלוחות של תאי עצב. חלק מהסיבים מובילים מידע תחושתי אל מערכת העצבים המרכזית, ואחרים מעבירים פקודות אל שרירים ובלוטות. מעטפות מבודדות סביב סיבים רבים מסייעות להעברה יעילה של המסרים.";
        if ("heart".equals(art)) return "הלב נמצא בבית החזה, בין הריאות, ונוטה מעט לצד שמאל. הוא מחולק לארבעה חללים: שתי עליות ושני חדרים, וביניהם מסתמים המכוונים את זרימת הדם. הצד הימני מזרים דם אל הריאות והצד השמאלי מזרים דם אל הגוף.";
        if ("vessels".equals(art)) return "כלי הדם כוללים עורקים, ורידים ונימים. דופנות העורקים עבות וגמישות יחסית, הוורידים מחזירים את הדם אל הלב, והנימים בעלי דופן דקה המאפשרת חילוף חומרים עם הרקמות. כלי הדם יוצרים רשת מסועפת בכל הגוף.";
        if ("blood".equals(art)) return "הדם מורכב מפלזמה ומרכיבים תאיים. תאי הדם האדומים מכילים המוגלובין ונושאים חמצן, תאי הדם הלבנים משתתפים בהגנה, וטסיות הדם מסייעות בתהליך הקרישה. התמונה המיקרוסקופית מדגימה תאי דם ולא איבר שלם.";
        if ("nose".equals(art)) return "חלל האף מחולק לשני מעברים ומכוסה רירית עשירה בכלי דם ובתאים המפרישים ריר. שערות וריסים זעירים מסייעים לסנן חלקיקים, והרירית מחממת ומלחלחת את האוויר לפני שהוא ממשיך בדרכי הנשימה.";
        if ("trachea".equals(art)) return "קנה הנשימה הוא צינור גמיש המחבר בין אזור הגרון לבין הסמפונות. טבעות סחוס בצורת האות ח' מסייעות למנוע את קריסתו, וריר וריסים זעירים לוכדים ומסיעים חלקיקים כלפי מעלה. בתחתיתו הוא מתפצל לשני סמפונות ראשיים.";
        if ("lungs".equals(art)) return "הריאות ממלאות חלק גדול מבית החזה. הריאה הימנית מחולקת לשלוש אונות והשמאלית לשתי אונות, כדי לפנות מקום ללב. בתוך הריאות הסמפונות מתפצלים לצינורות דקים המסתיימים בנאדיות זעירות שבהן מתבצע חילוף הגזים.";
        if ("diaphragm".equals(art)) return "הסרעפת היא שריר רחב בצורת כיפה הנמצא מתחת לריאות ומפריד בין חלל החזה לחלל הבטן. בזמן שאיפה היא מתכווצת, יורדת ומגדילה את נפח בית החזה. בזמן הרפיה היא עולה בחזרה ומסייעת להוצאת האוויר.";
        if ("mouth".equals(art)) return "חלל הפה כולל שיניים, לשון, חך ופתחים של בלוטות הרוק. השיניים חותכות וטוחנות, הלשון מערבבת את המזון ומסייעת בבליעה, והרוק מרטיב אותו ומתחיל את פירוק העמילן.";
        if ("esophagus".equals(art)) return "הוושט הוא צינור שרירי המחבר בין הלוע לקיבה. דפנותיו מפעילות גלים מתואמים של כיווץ והרפיה, הנקראים תנועה פריסטלטית, וכך המזון מתקדם גם כאשר הגוף אינו נמצא במצב זקוף.";
        if ("stomach".equals(art)) return "הקיבה היא שק שרירי בעל קימור פנימי וחיצוני, והיא נמצאת בחלק העליון של הבטן. בדופנה קפלים המאפשרים לה להתרחב, ובלוטות מפרישות חומצה ואנזימים. תנועות ערבול הופכות את המזון לתערובת נוזלית למחצה.";
        if ("smallintestine".equals(art)) return "המעי הדק מחולק לתריסריון, למעי הריק ולמעי העקום. פני השטח הפנימיים שלו מכוסים קפלים, סיסים ומיקרו־סיסים שמגדילים מאוד את שטח הספיגה. רוב חומרי המזון המעוכלים נספגים דרך דופנו.";
        if ("largeintestine".equals(art)) return "המעי הגס כולל את המעי העיוור, המעי העולה, הרוחבי, היורד והסיגמואידי. הוא סופג מים ומלחים משאריות המזון ומסייע בעיצוב התוכן המוצק. חיידקי המעי משתתפים בפירוק חומרים מסוימים וביצירת תרכובות שונות.";
        if ("liver".equals(art)) return "הכבד נמצא בעיקר בחלק הימני העליון של חלל הבטן, מתחת לסרעפת. הוא בנוי מאונות ומקבל דם ממערכת העיכול וממחזור הדם הכללי. בין תפקידיו עיבוד חומרי מזון, אגירת גליקוגן, ייצור חלבונים ויצירת מרה.";
        if ("pancreas".equals(art)) return "הלבלב נמצא מאחורי הקיבה, והוא כולל ראש, גוף וזנב. חלק מתאיו מפרישים אנזימי עיכול אל התריסריון, ותאים אחרים מפרישים הורמונים לדם. כך הוא משתתף גם בעיכול וגם בבקרה על רמת הסוכר.";
        if ("kidneys".equals(art)) return "הכליות נמצאות בחלק האחורי של חלל הבטן, משני צדי עמוד השדרה. בכל כליה יש קליפה חיצונית, לשד פנימי ואגן כליה. יחידות הסינון הזעירות, הנפרונים, מסננות את הדם ומווסתות את כמות המים, המלחים וחומרי הפסולת.";
        if ("bladder".equals(art)) return "שלפוחית השתן היא איבר חלול וגמיש הממוקם באגן. דופנה בנויה משריר חלק המסוגל להימתח כשהיא מתמלאת ולהתכווץ בזמן התרוקנות. השתן מגיע אליה מהכליות דרך שני השופכנים.";
        if ("skull".equals(art)) return "הגולגולת בנויה מעצמות שטוחות וחזקות המחוברות ברובן בתפרים. החלק העליון מקיף ומגן על המוח, ועצמות הפנים יוצרות את מבנה הפנים ותומכות בחלק ממערכות החושים והלעיסה.";
        if ("spine".equals(art)) return "עמוד השדרה מורכב מחוליות צוואריות, חזיות, מותניות, עצם העצה ועצם העוקץ. בין רבות מהחוליות נמצאים דיסקים סחוסיים הבולמים זעזועים. המבנה מאפשר יציבות לצד כיפוף וסיבוב במידה מבוקרת.";
        if ("ribs".equals(art)) return "בגוף האדם יש בדרך כלל 12 זוגות צלעות. הן מחוברות מאחור לחוליות החזה, ורובן מתחברות מלפנים לעצם החזה באמצעות סחוס. כלוב הצלעות מגן על הלב והריאות ומשתתף בתנועות הנשימה.";
        if ("bone".equals(art)) return "עצם בנויה מרקמה צפופה מבחוץ ומרקמה ספוגית בחלקה הפנימי. מח העצם נמצא בחללים מסוימים ומשתתף ביצירת תאי דם. העצמות משמשות תמיכה, הגנה ומנוף לפעולת השרירים.";
        if ("joint".equals(art)) return "במפרקים ניידים קצות העצמות מצופים סחוס מפרקי המפחית חיכוך. קופסית המפרק ורצועות מסייעות לייצובו, ובמפרקים סינוביאליים נוזל מפרקי מסייע לתנועה חלקה. צורת המפרק קובעת את כיווני התנועה האפשריים.";
        if ("muscle".equals(art)) return "שריר שלד בנוי מצרורות של סיבי שריר, המחולקים למבנים קטנים יותר שבתוכם חלבונים מתכווצים. גידים מחברים שרירים לעצמות ומעבירים את כוח הכיווץ. שרירים פועלים בתיאום כדי ליצור תנועות מדויקות.";
        if ("smooth".equals(art)) return "שריר חלק מורכב מתאים מאורכים בעלי קצוות צרים. הוא נמצא בדפנות של איברים חלולים ושל כלי דם, ופועל לרוב ללא שליטה מודעת. ההתכווצות שלו איטית ומתמשכת יחסית ומווסתת על ידי מערכת העצבים והורמונים.";
        if ("skin".equals(art)) return "העור כולל שכבה חיצונית הנקראת אפידרמיס, שכבת דרמיס עמוקה יותר ורקמה תת־עורית. בדרמיס מצויים כלי דם, קצות עצבים, בלוטות זיעה וזקיקי שיער. יחד השכבות יוצרות מחסום הגנה ומסייעות בוויסות חום ובתחושה.";
        if ("hair".equals(art)) return "השערה צומחת מתוך זקיק הנמצא בעור. החלק הגלוי בנוי בעיקר מקרטין, ובבסיס הזקיק נמצא אזור הצמיחה. זקיקי השיער קשורים גם לבלוטות חלב ולשרירים זעירים.";
        if ("nail".equals(art)) return "הציפורן היא לוחית קשה ושקופה יחסית העשויה קרטין. היא נוצרת באזור המכונה מטריקס, מתקדמת מעל מיטת הציפורן ומגנה על קצה האצבע. צורתה ומבנה שכבותיה מאפשרים לה לתמוך בפעולות עדינות.";
        if ("pituitary".equals(art)) return "בלוטת יותרת המוח היא בלוטה קטנה בבסיס המוח, המחוברת לאזור ההיפותלמוס. היא כוללת אונה קדמית ואונה אחורית, וכל אחת מהן קשורה להפרשת הורמונים שונים. התמונה כאן מציגה את המוח כולו ולא תקריב של הבלוטה.";
        if ("thyroid".equals(art)) return "בלוטת התריס נמצאת בחלק הקדמי של הצוואר, מתחת לגרון, ושתי אונותיה מחוברות ברצועת רקמה מרכזית. היא מייצרת הורמונים המשפיעים על קצב חילוף החומרים, הפקת חום ושימוש באנרגיה.";
        if ("adrenal".equals(art)) return "בלוטות יותרת הכליה נמצאות מעל כל אחת מהכליות. כל בלוטה כוללת קליפה חיצונית וליבה פנימית, והן מפרישות הורמונים המשתתפים בוויסות חילוף החומרים, מאזן המלחים ותגובות הגוף למצבי מאמץ.";
        return "האיבר הוא חלק ממערכת הפועלת בשיתוף עם מערכות נוספות. מבנהו ותפקידיו מותאמים לפעילות הכוללת של הגוף.";
    }

    private String extraFor(String art) {
        if ("brain".equals(art)) return "המוח צורך אספקה רציפה של חמצן וגלוקוז דרך מחזור הדם. הוא מתקשר עם חוט השדרה ועם עצבים היקפיים כדי לשלב מידע תחושתי ולהפיק תגובות.";
        if ("spinal".equals(art)) return "בנוסף להעברת מסרים, חוט השדרה משתתף ברפלקסים מהירים. פעולות אלה מאפשרות תגובה ראשונית לפני עיבוד מלא של המידע במוח.";
        if ("nerves".equals(art)) return "עצבים תחושתיים ומוטוריים משתלבים במסלולים מורכבים. חלק מהעצבים מכילים גם סיבים משני הסוגים.";
        if ("heart".equals(art)) return "מערכת הולכה חשמלית מתאמת את התכווצות חללי הלב. מסתמי הלב מונעים חזרה של דם בכיוון הלא נכון.";
        if ("vessels".equals(art)) return "בדופנות כלי הדם יש שריר חלק ורקמה אלסטית בכמויות שונות. המבנה שלהם מותאם ללחץ ולתפקיד של כל סוג כלי דם.";
        if ("blood".equals(art)) return "הפלזמה מובילה גם הורמונים, מלחים וחלבונים. הדם מסייע בשמירה על חום הגוף ועל איזון פנימי.";
        if ("lungs".equals(art)) return "חילוף הגזים מתבצע דרך מחסום דק בין האוויר בנאדיות לנימי הדם. החמצן נקשר להמוגלובין שבתאי הדם האדומים.";
        if ("mouth".equals(art)) return "בלוטות הרוק נמצאות באזורים שונים סביב חלל הפה. פעולת הלעיסה והרטבת המזון מכינות אותו להמשך המעבר במערכת העיכול.";
        if ("stomach".equals(art)) return "הקיבה משחררת את תכולתה בהדרגה אל המעי הדק. שכבת ריר מגינה על דופנה מפני החומציות.";
        if ("smallintestine".equals(art)) return "חומרי מזון מסיסים במים עוברים ברובם אל נימי הדם, וחלק מתוצרי פירוק השומנים עוברים תחילה אל כלי הלימפה.";
        if ("largeintestine".equals(art)) return "תנועות שריריות מקדמות את התוכן לאורך המעי. אוכלוסיית החיידקים משתנה בהתאם לתזונה ולגורמים נוספים.";
        if ("liver".equals(art)) return "הכבד גם מאחסן ויטמינים ומינרלים מסוימים, מפרק תרכובות שונות ומייצר מרה המסייעת בעיכול שומנים.";
        if ("pancreas".equals(art)) return "הפרשות העיכול של הלבלב מגיעות למעי דרך צינור ייעודי. ההורמונים שלו פועלים יחד עם איברים נוספים לשמירה על איזון הסוכר.";
        if ("kidneys".equals(art)) return "הכליות משתתפות גם בוויסות חומציות הדם ובלחץ הדם. השתן שנוצר נאסף באגן הכליה וממשיך דרך השופכנים.";
        if ("bladder".equals(art)) return "השתן נשמר בשלפוחית עד לפינויו. מערכת העצבים מתאמת בין תחושת המילוי לבין פעילות שרירי השלפוחית.";
        if ("skull".equals(art)) return "העצמות מחוברות במפרקים שונים, ובאזור הלסת קיים מפרק המאפשר לעיסה ודיבור. הגולגולת מגינה גם על חלק ממבני השמיעה.";
        if ("spine".equals(art)) return "הרצועות והשרירים שסביב החוליות מסייעים לשמור על יציבות. תעלת השדרה מגנה על חוט השדרה.";
        if ("ribs".equals(art)) return "המרווחים בין הצלעות מכילים שרירים וכלי דם. השרירים הבין־צלעיים מסייעים בשינוי נפח בית החזה.";
        if ("bone".equals(art)) return "העצמות הן רקמה חיה המתחדשת כל הזמן. תאים בונים ומפרקים רקמת עצם בהתאם לצורכי הגוף.";
        if ("joint".equals(art)) return "רצועות מחברות עצם לעצם, ואילו גידים מחברים שריר לעצם. שניהם תורמים ליציבות ולתנועה.";
        if ("muscle".equals(art)) return "שרירי השלד זקוקים לאספקת דם ועצבים. בזמן פעילות הם צורכים אנרגיה ומשחררים חום.";
        if ("smooth".equals(art)) return "שריר חלק מסייע להניע תוכן לאורך מערכת העיכול ולווסת את קוטר כלי הדם. פעולתו מתרחשת גם בזמן מנוחה.";
        if ("skin".equals(art)) return "העור מכיל תאי חישה המאפשרים להרגיש מגע, לחץ, חום וקור. הזיעה והתאמת זרימת הדם לעור מסייעות בוויסות הטמפרטורה.";
        if ("hair".equals(art)) return "השיער עשוי לסייע בהגנה ובתחושה. קצב הצמיחה ומאפייני השיער משתנים בין אזורי הגוף ובין אנשים.";
        if ("nail".equals(art)) return "הציפורניים גדלות בהדרגה מאזור המטריקס. הן מסייעות בהגנה על קצות האצבעות ובביצוע פעולות אחיזה מדויקות.";
        if ("pituitary".equals(art)) return "פעילות הבלוטה קשורה לאותות מההיפותלמוס. הורמונים שהיא מפרישה משפיעים על פעילות בלוטות ואיברים נוספים.";
        if ("thyroid".equals(art)) return "הבלוטה זקוקה ליוד כחומר גלם ליצירת הורמוני התריס. פעילותה מתואמת באמצעות מסרים הורמונליים ממערכת הבקרה.";
        if ("adrenal".equals(art)) return "הקליפה והליבה מפרישות קבוצות הורמונים שונות. ההפרשה משתנה בהתאם לצורכי הגוף ולמסרים ממערכת העצבים והמערכת ההורמונלית.";
        return "האיבר משתתף בפעולה מתואמת עם איברים נוספים באותה מערכת.";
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
