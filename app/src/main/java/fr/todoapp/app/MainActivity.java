package fr.todoapp.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.Space;
import android.widget.Spinner;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity {
    private static final int BG = Color.rgb(244, 248, 247);
    private static final int INK = Color.rgb(24, 49, 57);
    private static final int MUTED = Color.rgb(111, 132, 136);
    private static final int BRAND = Color.rgb(22, 134, 125);
    private static final int BRAND_DARK = Color.rgb(22, 77, 89);
    private static final int BRAND_SOFT = Color.rgb(230, 244, 240);
    private static final int LINE = Color.rgb(224, 235, 233);
    private static final int GREEN = Color.rgb(55, 143, 103);
    private static final int GREEN_SOFT = Color.rgb(233, 246, 238);
    private static final int AMBER = Color.rgb(193, 126, 48);
    private static final int AMBER_SOFT = Color.rgb(250, 242, 229);
    private static final int HERO_LABEL = Color.rgb(192, 231, 220);
    private static final int HERO_PROGRESS = Color.rgb(185, 238, 219);

    private Store store;
    private LinearLayout root;
    private String filter = "Toutes";

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(Color.WHITE);
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        store = new Store(this);
        showList();
    }

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private GradientDrawable shape(int color, int radius) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radius));
        return drawable;
    }

    private GradientDrawable gradient(int start, int end, int radius) {
        GradientDrawable drawable = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR, new int[]{start, end});
        drawable.setCornerRadius(dp(radius));
        return drawable;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        if (bold) view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        view.setIncludeFontPadding(false);
        return view;
    }

    private LinearLayout column() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        return layout;
    }

    private LinearLayout row() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.HORIZONTAL);
        layout.setGravity(Gravity.CENTER_VERTICAL);
        return layout;
    }

    private LinearLayout.LayoutParams lp(int width, int height) {
        return new LinearLayout.LayoutParams(width, height);
    }

    private void pad(View view, int left, int top, int right, int bottom) {
        view.setPadding(dp(left), dp(top), dp(right), dp(bottom));
    }

    private void setup() {
        root = column();
        root.setBackgroundColor(BG);
        setContentView(root);
    }

    private void showList() {
        setup();

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        LinearLayout content = column();
        pad(content, 22, 18, 22, 20);
        scroll.addView(content);

        LinearLayout top = row();
        TextView logo = text("✓", 22, Color.WHITE, true);
        logo.setGravity(Gravity.CENTER);
        logo.setBackground(gradient(BRAND, BRAND_DARK, 16));
        top.addView(logo, lp(dp(48), dp(48)));

        LinearLayout brand = column();
        TextView appName = text("Todo App", 18, INK, true);
        TextView date = text(capitalize(new SimpleDateFormat("EEEE d MMMM", Locale.FRENCH)
                .format(new Date())), 12, MUTED, false);
        LinearLayout.LayoutParams dateParams = lp(-2, -2);
        dateParams.topMargin = dp(4);
        brand.addView(appName);
        brand.addView(date, dateParams);
        LinearLayout.LayoutParams brandParams = new LinearLayout.LayoutParams(0, -2, 1);
        brandParams.leftMargin = dp(12);
        top.addView(brand, brandParams);

        TextView badge = text("✨", 20, INK, false);
        badge.setGravity(Gravity.CENTER);
        badge.setBackground(shape(Color.WHITE, 16));
        top.addView(badge, lp(dp(46), dp(46)));
        content.addView(top);

        TextView greeting = text("Bonjour 👋", 28, INK, true);
        LinearLayout.LayoutParams greetingParams = lp(-1, -2);
        greetingParams.topMargin = dp(26);
        content.addView(greeting, greetingParams);
        TextView encouragement = text("Un petit pas après l’autre, vous avancez.", 14, MUTED, false);
        LinearLayout.LayoutParams encouragementParams = lp(-1, -2);
        encouragementParams.topMargin = dp(7);
        content.addView(encouragement, encouragementParams);

        int total = 0;
        int done = 0;
        Cursor counts = store.db.rawQuery(
                "SELECT COUNT(*), SUM(CASE WHEN status='Terminée' THEN 1 ELSE 0 END) FROM tasks", null);
        if (counts.moveToFirst()) {
            total = counts.getInt(0);
            done = counts.getInt(1);
        }
        counts.close();

        LinearLayout summary = column();
        summary.setBackground(gradient(BRAND_DARK, BRAND, 22));
        pad(summary, 20, 20, 20, 18);
        LinearLayout.LayoutParams summaryParams = lp(-1, -2);
        summaryParams.topMargin = dp(21);
        content.addView(summary, summaryParams);

        LinearLayout summaryHead = row();
        LinearLayout summaryText = column();
        summaryText.addView(text("AUJOURD'HUI", 11, HERO_LABEL, true));
        TextView remaining = text(total - done + (total - done > 1 ? " tâches à faire" : " tâche à faire"),
                21, Color.WHITE, true);
        LinearLayout.LayoutParams remainingParams = lp(-1, -2);
        remainingParams.topMargin = dp(8);
        summaryText.addView(remaining, remainingParams);
        summaryHead.addView(summaryText, new LinearLayout.LayoutParams(0, -2, 1));
        TextView progressNumber = text(total == 0 ? "0%" : (done * 100 / total) + "%", 20, Color.WHITE, true);
        progressNumber.setGravity(Gravity.CENTER);
        progressNumber.setBackground(shape(0x337fffff, 30));
        summaryHead.addView(progressNumber, lp(dp(58), dp(58)));
        summary.addView(summaryHead);

        ProgressBar progress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progress.setMax(100);
        progress.setProgress(total == 0 ? 0 : done * 100 / total);
        progress.setProgressTintList(ColorStateList.valueOf(HERO_PROGRESS));
        progress.setProgressBackgroundTintList(ColorStateList.valueOf(0x55ffffff));
        LinearLayout.LayoutParams progressParams = lp(-1, dp(7));
        progressParams.topMargin = dp(17);
        summary.addView(progress, progressParams);
        TextView progressCaption = text(done + " terminée" + (done > 1 ? "s" : "")
                + " sur " + total, 12, HERO_LABEL, false);
        LinearLayout.LayoutParams captionParams = lp(-1, -2);
        captionParams.topMargin = dp(9);
        summary.addView(progressCaption, captionParams);

        LinearLayout stats = row();
        LinearLayout.LayoutParams statsParams = lp(-1, -2);
        statsParams.topMargin = dp(12);
        content.addView(stats, statsParams);
        stats.addView(statCard("◷", "À terminer", String.valueOf(total - done), AMBER),
                new LinearLayout.LayoutParams(0, dp(87), 1));
        View gap = new View(this);
        stats.addView(gap, lp(dp(10), 1));
        stats.addView(statCard("✓", "Terminées", String.valueOf(done), GREEN),
                new LinearLayout.LayoutParams(0, dp(87), 1));

        LinearLayout quickAdd = row();
        quickAdd.setBackground(shape(Color.WHITE, 17));
        quickAdd.setElevation(dp(2));
        pad(quickAdd, 13, 5, 6, 5);
        EditText quickTitle = new EditText(this);
        quickTitle.setSingleLine(true);
        quickTitle.setTextSize(14);
        quickTitle.setHint("Ajouter une tâche rapidement…");
        quickTitle.setHintTextColor(MUTED);
        quickTitle.setTextColor(INK);
        quickTitle.setBackgroundColor(Color.TRANSPARENT);
        quickAdd.addView(quickTitle, new LinearLayout.LayoutParams(0, dp(48), 1));
        TextView quickButton = text("＋", 25, Color.WHITE, false);
        quickButton.setGravity(Gravity.CENTER);
        quickButton.setBackground(shape(BRAND, 13));
        quickAdd.addView(quickButton, lp(dp(46), dp(42)));
        quickButton.setOnClickListener(v -> {
            String title = quickTitle.getText().toString().trim();
            if (title.isEmpty()) {
                quickTitle.setError("Saisissez un titre");
                return;
            }
            store.db.execSQL("INSERT INTO tasks(title,description,due,status) VALUES(?,?,?,?)",
                    new Object[]{title, "", "", "À faire"});
            showList();
        });
        LinearLayout.LayoutParams quickParams = lp(-1, -2);
        quickParams.topMargin = dp(14);
        content.addView(quickAdd, quickParams);

        LinearLayout listHeading = row();
        TextView listTitle = text("Mes tâches", 20, INK, true);
        listHeading.addView(listTitle, new LinearLayout.LayoutParams(0, -2, 1));
        TextView addTask = text("＋  Nouvelle", 13, BRAND, true);
        pad(addTask, 13, 10, 13, 10);
        addTask.setBackground(shape(BRAND_SOFT, 13));
        addTask.setOnClickListener(v -> editor(-1));
        listHeading.addView(addTask);
        LinearLayout.LayoutParams headingParams = lp(-1, -2);
        headingParams.topMargin = dp(25);
        headingParams.bottomMargin = dp(12);
        content.addView(listHeading, headingParams);

        HorizontalScrollView filters = new HorizontalScrollView(this);
        filters.setHorizontalScrollBarEnabled(false);
        LinearLayout filterRow = row();
        String[] choices = {"Toutes", "À faire", "En cours", "Terminée"};
        for (String choice : choices) {
            TextView chip = text(choice, 13, choice.equals(filter) ? Color.WHITE : MUTED, true);
            chip.setGravity(Gravity.CENTER);
            chip.setBackground(shape(choice.equals(filter) ? BRAND : Color.WHITE, 20));
            pad(chip, 17, 10, 17, 10);
            LinearLayout.LayoutParams chipParams = lp(-2, -2);
            chipParams.rightMargin = dp(8);
            filterRow.addView(chip, chipParams);
            chip.setOnClickListener(v -> {
                filter = choice;
                showList();
            });
        }
        filters.addView(filterRow);
        content.addView(filters);

        String query = "SELECT id,title,description,due,status FROM tasks";
        String[] args = null;
        if (!"Toutes".equals(filter)) {
            query += " WHERE status=?";
            args = new String[]{filter};
        }
        query += " ORDER BY CASE WHEN status='Terminée' THEN 1 ELSE 0 END, "
                + "CASE WHEN due='' THEN 1 ELSE 0 END, substr(due,7,4)||substr(due,4,2)||substr(due,1,2)";
        Cursor tasks = store.db.rawQuery(query, args);
        if (!tasks.moveToFirst()) {
            LinearLayout empty = column();
            empty.setGravity(Gravity.CENTER);
            empty.setBackground(shape(Color.WHITE, 19));
            pad(empty, 22, 27, 22, 27);
            TextView icon = text("✦", 26, BRAND, true);
            icon.setGravity(Gravity.CENTER);
            empty.addView(icon);
            TextView title = text("Rien dans cette catégorie", 15, INK, true);
            title.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams emptyTitleParams = lp(-1, -2);
            emptyTitleParams.topMargin = dp(9);
            empty.addView(title, emptyTitleParams);
            TextView hint = text("Ajoutez une tâche pour commencer.", 13, MUTED, false);
            hint.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams hintParams = lp(-1, -2);
            hintParams.topMargin = dp(6);
            empty.addView(hint, hintParams);
            LinearLayout.LayoutParams emptyParams = lp(-1, -2);
            emptyParams.topMargin = dp(12);
            content.addView(empty, emptyParams);
        } else {
            do {
                content.addView(taskCard(tasks.getLong(0), tasks.getString(1), tasks.getString(2),
                        tasks.getString(3), tasks.getString(4)));
            } while (tasks.moveToNext());
        }
        tasks.close();

        TextView footer = text("Vos tâches sont enregistrées sur cet appareil.", 11, MUTED, false);
        footer.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams footerParams = lp(-1, -2);
        footerParams.topMargin = dp(17);
        content.addView(footer, footerParams);

        addBottomBar();
    }

    private String capitalize(String value) {
        if (value == null || value.length() == 0) return "";
        return value.substring(0, 1).toUpperCase(Locale.FRENCH) + value.substring(1);
    }

    private View statCard(String iconText, String label, String value, int accent) {
        LinearLayout card = row();
        card.setBackground(shape(Color.WHITE, 17));
        card.setElevation(dp(1));
        pad(card, 12, 12, 12, 12);
        TextView icon = text(iconText, 18, accent, true);
        icon.setGravity(Gravity.CENTER);
        int iconBackground = accent == GREEN ? GREEN_SOFT
                : accent == AMBER ? AMBER_SOFT : BRAND_SOFT;
        icon.setBackground(shape(iconBackground, 12));
        card.addView(icon, lp(dp(38), dp(38)));
        LinearLayout labels = column();
        TextView count = text(value, 17, INK, true);
        TextView caption = text(label, 11, MUTED, false);
        labels.addView(count);
        LinearLayout.LayoutParams captionParams = lp(-2, -2);
        captionParams.topMargin = dp(4);
        labels.addView(caption, captionParams);
        LinearLayout.LayoutParams labelsParams = new LinearLayout.LayoutParams(0, -2, 1);
        labelsParams.leftMargin = dp(10);
        card.addView(labels, labelsParams);
        return card;
    }

    private void addBottomBar() {
        LinearLayout bar = row();
        bar.setBackgroundColor(Color.WHITE);
        bar.setElevation(dp(8));
        pad(bar, 20, 10, 20, 10);
        root.addView(bar, lp(-1, dp(66)));

        TextView current = text("✓   Mes tâches", 14, BRAND, true);
        current.setGravity(Gravity.CENTER);
        current.setBackground(shape(BRAND_SOFT, 17));
        bar.addView(current, new LinearLayout.LayoutParams(0, dp(46), 1));

        TextView add = text("＋   Ajouter", 14, Color.WHITE, true);
        add.setGravity(Gravity.CENTER);
        add.setBackground(shape(BRAND, 17));
        LinearLayout.LayoutParams addParams = new LinearLayout.LayoutParams(0, dp(46), 1);
        addParams.leftMargin = dp(10);
        bar.addView(add, addParams);
        add.setOnClickListener(v -> editor(-1));
    }

    private View taskCard(long id, String title, String description, String due, String status) {
        LinearLayout card = row();
        card.setBackground(shape(Color.WHITE, 17));
        card.setElevation(dp(2));
        pad(card, 11, 12, 10, 12);
        LinearLayout.LayoutParams cardParams = lp(-1, -2);
        cardParams.topMargin = dp(9);
        card.setLayoutParams(cardParams);

        CheckBox check = new CheckBox(this);
        check.setButtonTintList(ColorStateList.valueOf("Terminée".equals(status) ? GREEN : BRAND));
        check.setChecked("Terminée".equals(status));
        card.addView(check, lp(dp(40), dp(44)));

        LinearLayout info = column();
        TextView name = text(title, 15, INK, true);
        if ("Terminée".equals(status)) {
            name.setPaintFlags(name.getPaintFlags() | android.graphics.Paint.STRIKE_THRU_TEXT_FLAG);
            name.setTextColor(MUTED);
        }
        info.addView(name);
        String details = (due == null || due.isEmpty()) ? "Sans échéance" : "◷  " + due;
        if (description != null && !description.isEmpty()) details += "  ·  " + description;
        TextView subtitle = text(details, 12, MUTED, false);
        subtitle.setMaxLines(1);
        subtitle.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams subtitleParams = lp(-1, -2);
        subtitleParams.topMargin = dp(6);
        info.addView(subtitle, subtitleParams);
        LinearLayout.LayoutParams infoParams = new LinearLayout.LayoutParams(0, -2, 1);
        infoParams.leftMargin = dp(5);
        card.addView(info, infoParams);

        TextView delete = text("×", 23, MUTED, false);
        delete.setGravity(Gravity.CENTER);
        card.addView(delete, lp(dp(34), dp(42)));

        check.setOnClickListener(v -> {
            store.db.execSQL("UPDATE tasks SET status=? WHERE id=?",
                    new Object[]{check.isChecked() ? "Terminée" : "À faire", id});
            showList();
        });
        info.setOnClickListener(v -> detail(id));
        delete.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle("Supprimer la tâche ?")
                .setMessage(title)
                .setNegativeButton("Annuler", null)
                .setPositiveButton("Supprimer", (dialog, which) -> {
                    store.db.delete("tasks", "id=?", new String[]{String.valueOf(id)});
                    showList();
                }).show());
        return card;
    }

    private void detail(long id) {
        Cursor cursor = store.db.rawQuery("SELECT title,description,due,status FROM tasks WHERE id=?",
                new String[]{String.valueOf(id)});
        if (!cursor.moveToFirst()) {
            cursor.close();
            showList();
            return;
        }
        String title = cursor.getString(0);
        String description = cursor.getString(1);
        String due = cursor.getString(2);
        String status = cursor.getString(3);
        cursor.close();

        setup();
        ScrollView scroll = new ScrollView(this);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        LinearLayout body = column();
        pad(body, 22, 20, 22, 24);
        scroll.addView(body);

        TextView back = text("‹   Mes tâches", 15, BRAND, true);
        back.setOnClickListener(v -> showList());
        body.addView(back);

        TextView eyebrow = text("DÉTAIL DE LA TÂCHE", 11, MUTED, true);
        LinearLayout.LayoutParams eyebrowParams = lp(-1, -2);
        eyebrowParams.topMargin = dp(32);
        body.addView(eyebrow, eyebrowParams);
        TextView heading = text(title, 27, INK, true);
        LinearLayout.LayoutParams headingParams = lp(-1, -2);
        headingParams.topMargin = dp(10);
        body.addView(heading, headingParams);

        TextView statusBadge = text(status, 13, BRAND, true);
        statusBadge.setBackground(shape(BRAND_SOFT, 13));
        pad(statusBadge, 13, 9, 13, 9);
        LinearLayout.LayoutParams badgeParams = lp(-2, -2);
        badgeParams.topMargin = dp(16);
        body.addView(statusBadge, badgeParams);

        LinearLayout infoCard = column();
        infoCard.setBackground(shape(Color.WHITE, 19));
        pad(infoCard, 17, 17, 17, 17);
        LinearLayout.LayoutParams infoCardParams = lp(-1, -2);
        infoCardParams.topMargin = dp(24);
        body.addView(infoCard, infoCardParams);
        infoCard.addView(text("ÉCHÉANCE", 11, MUTED, true));
        TextView dueValue = text((due == null || due.isEmpty()) ? "Aucune date définie" : "◷   " + due,
                15, INK, false);
        LinearLayout.LayoutParams dueParams = lp(-1, -2);
        dueParams.topMargin = dp(8);
        infoCard.addView(dueValue, dueParams);
        TextView descriptionLabel = text("DESCRIPTION", 11, MUTED, true);
        LinearLayout.LayoutParams descriptionLabelParams = lp(-1, -2);
        descriptionLabelParams.topMargin = dp(22);
        infoCard.addView(descriptionLabel, descriptionLabelParams);
        TextView descriptionValue = text((description == null || description.isEmpty())
                ? "Aucune description." : description, 15, INK, false);
        descriptionValue.setLineSpacing(dp(3), 1f);
        LinearLayout.LayoutParams descriptionValueParams = lp(-1, -2);
        descriptionValueParams.topMargin = dp(8);
        infoCard.addView(descriptionValue, descriptionValueParams);

        Space spacer = new Space(this);
        body.addView(spacer, lp(1, dp(22)));
        TextView edit = actionButton("Modifier la tâche", BRAND, Color.WHITE);
        body.addView(edit, lp(-1, dp(52)));
        edit.setOnClickListener(v -> editor(id));
        TextView delete = actionButton("Supprimer cette tâche", 0xffffeeee, 0xffc24e58);
        LinearLayout.LayoutParams deleteParams = lp(-1, dp(50));
        deleteParams.topMargin = dp(9);
        body.addView(delete, deleteParams);
        delete.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setMessage("Supprimer cette tâche ?")
                .setNegativeButton("Annuler", null)
                .setPositiveButton("Supprimer", (dialog, which) -> {
                    store.db.delete("tasks", "id=?", new String[]{String.valueOf(id)});
                    showList();
                }).show());
    }

    private TextView actionButton(String value, int background, int foreground) {
        TextView button = text(value, 15, foreground, true);
        button.setGravity(Gravity.CENTER);
        button.setBackground(shape(background, 15));
        return button;
    }

    private void editor(long id) {
        String oldTitle = "";
        String oldDescription = "";
        String oldDue = "";
        String oldStatus = "À faire";
        if (id > 0) {
            Cursor cursor = store.db.rawQuery("SELECT title,description,due,status FROM tasks WHERE id=?",
                    new String[]{String.valueOf(id)});
            if (cursor.moveToFirst()) {
                oldTitle = cursor.getString(0);
                oldDescription = cursor.getString(1);
                oldDue = cursor.getString(2);
                oldStatus = cursor.getString(3);
            }
            cursor.close();
        }
        final String initialTitle = oldTitle;
        final String initialDescription = oldDescription;
        final String initialDue = oldDue;
        final String initialStatus = oldStatus;

        setup();
        ScrollView scroll = new ScrollView(this);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        LinearLayout body = column();
        pad(body, 22, 20, 22, 24);
        scroll.addView(body);

        TextView back = text("‹   Annuler", 15, BRAND, true);
        back.setOnClickListener(v -> {
            if (id > 0) detail(id);
            else showList();
        });
        body.addView(back);
        TextView heading = text(id > 0 ? "Modifier la tâche" : "Nouvelle tâche", 27, INK, true);
        LinearLayout.LayoutParams headingParams = lp(-1, -2);
        headingParams.topMargin = dp(27);
        headingParams.bottomMargin = dp(23);
        body.addView(heading, headingParams);

        body.addView(text("TITRE", 11, MUTED, true));
        EditText title = input("Ex. Préparer le rapport");
        title.setText(initialTitle);
        LinearLayout.LayoutParams titleParams = lp(-1, dp(54));
        titleParams.topMargin = dp(8);
        body.addView(title, titleParams);

        TextView descriptionLabel = text("DESCRIPTION", 11, MUTED, true);
        LinearLayout.LayoutParams descriptionLabelParams = lp(-1, -2);
        descriptionLabelParams.topMargin = dp(20);
        body.addView(descriptionLabel, descriptionLabelParams);
        EditText description = input("Ajouter quelques détails…");
        description.setText(initialDescription);
        description.setSingleLine(false);
        description.setGravity(Gravity.TOP);
        description.setMinLines(4);
        description.setPadding(dp(14), dp(13), dp(14), dp(13));
        LinearLayout.LayoutParams descriptionParams = lp(-1, dp(118));
        descriptionParams.topMargin = dp(8);
        body.addView(description, descriptionParams);

        TextView dueLabel = text("DATE D'ÉCHÉANCE", 11, MUTED, true);
        LinearLayout.LayoutParams dueLabelParams = lp(-1, -2);
        dueLabelParams.topMargin = dp(20);
        body.addView(dueLabel, dueLabelParams);
        LinearLayout dateRow = row();
        dateRow.setBackground(shape(Color.WHITE, 14));
        pad(dateRow, 14, 0, 14, 0);
        TextView dateValue = text(initialDue.isEmpty() ? "Choisir une date" : initialDue, 15,
                initialDue.isEmpty() ? MUTED : INK, false);
        dateRow.addView(dateValue, new LinearLayout.LayoutParams(0, dp(52), 1));
        dateRow.addView(text("▦", 19, BRAND, true));
        LinearLayout.LayoutParams dateRowParams = lp(-1, -2);
        dateRowParams.topMargin = dp(8);
        body.addView(dateRow, dateRowParams);
        final String[] due = {initialDue};
        dateRow.setOnClickListener(v -> {
            Calendar now = Calendar.getInstance();
            new DatePickerDialog(this, (DatePicker view, int year, int month, int day) -> {
                due[0] = String.format(Locale.getDefault(), "%02d/%02d/%04d", day, month + 1, year);
                dateValue.setText(due[0]);
                dateValue.setTextColor(INK);
            }, now.get(Calendar.YEAR), now.get(Calendar.MONTH), now.get(Calendar.DAY_OF_MONTH)).show();
        });

        TextView statusLabel = text("STATUT", 11, MUTED, true);
        LinearLayout.LayoutParams statusLabelParams = lp(-1, -2);
        statusLabelParams.topMargin = dp(20);
        body.addView(statusLabel, statusLabelParams);
        Spinner status = new Spinner(this);
        String[] statuses = {"À faire", "En cours", "Terminée"};
        status.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, statuses));
        status.setSelection(Math.max(0, Arrays.asList(statuses).indexOf(initialStatus)));
        LinearLayout.LayoutParams statusParams = lp(-1, dp(50));
        statusParams.topMargin = dp(8);
        body.addView(status, statusParams);

        TextView save = actionButton(id > 0 ? "Enregistrer les modifications" : "Ajouter à ma liste",
                BRAND, Color.WHITE);
        LinearLayout.LayoutParams saveParams = lp(-1, dp(52));
        saveParams.topMargin = dp(25);
        body.addView(save, saveParams);
        save.setOnClickListener(v -> {
            String taskTitle = title.getText().toString().trim();
            if (taskTitle.isEmpty()) {
                title.setError("Le titre est obligatoire");
                return;
            }
            Object[] values = {taskTitle, description.getText().toString().trim(), due[0],
                    status.getSelectedItem().toString()};
            if (id > 0) {
                store.db.execSQL("UPDATE tasks SET title=?,description=?,due=?,status=? WHERE id=?",
                        new Object[]{values[0], values[1], values[2], values[3], id});
            } else {
                store.db.execSQL("INSERT INTO tasks(title,description,due,status) VALUES(?,?,?,?)", values);
            }
            showList();
        });
    }

    private EditText input(String hint) {
        EditText input = new EditText(this);
        input.setSingleLine(true);
        input.setTextSize(15);
        input.setHint(hint);
        input.setHintTextColor(MUTED);
        input.setTextColor(INK);
        input.setBackground(shape(Color.WHITE, 14));
        input.setPadding(dp(14), 0, dp(14), 0);
        return input;
    }

    private static class Store extends SQLiteOpenHelper {
        final SQLiteDatabase db;

        Store(Context context) {
            super(context, "tasks.db", null, 1);
            db = getWritableDatabase();
        }

        @Override
        public void onCreate(SQLiteDatabase database) {
            database.execSQL("CREATE TABLE tasks(id INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + "title TEXT NOT NULL,description TEXT,due TEXT,status TEXT)");
            database.execSQL("INSERT INTO tasks(title,description,due,status) VALUES(?,?,?,?)",
                    new Object[]{"Préparer la présentation", "Rassembler les idées principales et finaliser les diapositives.",
                            "30/11/2026", "En cours"});
            database.execSQL("INSERT INTO tasks(title,description,due,status) VALUES(?,?,?,?)",
                    new Object[]{"Faire les courses", "Acheter les produits de la semaine.", "01/12/2026", "À faire"});
            database.execSQL("INSERT INTO tasks(title,description,due,status) VALUES(?,?,?,?)",
                    new Object[]{"Répondre aux e-mails", "Traiter les messages importants.", "", "Terminée"});
        }

        @Override
        public void onUpgrade(SQLiteDatabase database, int oldVersion, int newVersion) {
            // No schema change yet.
        }
    }
}
