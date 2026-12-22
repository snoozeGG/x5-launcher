package io.github.x5launcher;

import android.app.Activity;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.RadioButton;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

/** Lists installed frontends, with every other app available below them. */
public class FrontendPickerActivity extends Activity {
    private static final String STATE_EXPANDED = "expanded";

    /** Rows are an App, a String heading or note, or SHOW_ALL. */
    private static final Object SHOW_ALL = new Object();

    private final List<Object> rows = new ArrayList<>();
    private final List<Frontends.App> frontends = new ArrayList<>();
    private final List<Frontends.App> others = new ArrayList<>();
    private final Adapter adapter = new Adapter();
    private String selectedPackage;
    private boolean expanded;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_picker);
        Ui.padForSystemBars(findViewById(R.id.root));
        expanded = state != null && state.getBoolean(STATE_EXPANDED);
        findViewById(R.id.back).setOnClickListener(v -> finish());
        ListView list = findViewById(R.id.list);
        list.setAdapter(adapter);
        list.setOnItemClickListener((parent, view, position, id) -> onRowClick(rows.get(position)));
    }

    @Override
    protected void onStart() {
        super.onStart();
        new Thread(() -> {
            Frontends.App selected = Frontends.selected(this);
            List<Frontends.App> apps = Frontends.allApps(this);
            runOnUiThread(() -> showApps(selected, apps));
        }).start();
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putBoolean(STATE_EXPANDED, expanded);
    }

    void showApps(Frontends.App selected, List<Frontends.App> apps) {
        selectedPackage = selected == null ? null : selected.packageName;
        frontends.clear();
        others.clear();
        for (Frontends.App app : apps) {
            // A hand-picked app joins the main list so the current choice is always in view.
            boolean main = Frontends.isFrontend(app) || app.packageName.equals(selectedPackage);
            (main ? frontends : others).add(app);
        }
        findViewById(R.id.loading).setVisibility(View.GONE);
        buildRows();
    }

    private void buildRows() {
        rows.clear();
        rows.add(getString(R.string.installed_frontends));
        if (frontends.isEmpty()) rows.add(getString(R.string.no_frontends));
        rows.addAll(frontends);
        if (expanded) {
            rows.add(getString(R.string.other_apps));
            rows.addAll(others);
        } else if (!others.isEmpty()) {
            rows.add(SHOW_ALL);
        }
        adapter.notifyDataSetChanged();
    }

    private void onRowClick(Object row) {
        if (row == SHOW_ALL) {
            expanded = true;
            buildRows();
        } else if (row instanceof Frontends.App) {
            Frontends.App app = (Frontends.App) row;
            new Prefs(this).setFrontend(app.packageName, app.label);
            finish();
        }
    }

    private final class Adapter extends BaseAdapter {
        @Override public int getCount() { return rows.size(); }
        @Override public Object getItem(int position) { return rows.get(position); }
        @Override public long getItemId(int position) { return position; }
        @Override public int getViewTypeCount() { return 3; }
        @Override public boolean areAllItemsEnabled() { return false; }

        @Override
        public boolean isEnabled(int position) {
            return getItemViewType(position) != 0;
        }

        @Override
        public int getItemViewType(int position) {
            Object row = rows.get(position);
            return row instanceof String ? 0 : row == SHOW_ALL ? 1 : 2;
        }

        @Override
        public View getView(int position, View view, ViewGroup parent) {
            int type = getItemViewType(position);
            if (view == null) {
                int layout = type == 0 ? R.layout.row_heading
                        : type == 1 ? R.layout.row_show_all : R.layout.row_app;
                view = LayoutInflater.from(parent.getContext()).inflate(layout, parent, false);
            }
            Object row = rows.get(position);
            if (type == 0) {
                ((TextView) view).setText((String) row);
            } else if (type == 2) {
                Frontends.App app = (Frontends.App) row;
                ((ImageView) view.findViewById(R.id.icon)).setImageDrawable(app.icon);
                ((TextView) view.findViewById(R.id.name)).setText(app.label);
                ((RadioButton) view.findViewById(R.id.radio))
                        .setChecked(app.packageName.equals(selectedPackage));
            }
            return view;
        }
    }
}
