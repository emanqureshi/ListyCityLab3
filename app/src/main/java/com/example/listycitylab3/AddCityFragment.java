package com.example.listycitylab3;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

public class AddCityFragment extends DialogFragment {

    public interface CityDialogListener {
        void addCity(City city);     // for ADD
        void refreshList();          // for EDIT (notifyDataSetChanged)
    }

    private CityDialogListener listener;

    // Key used for Bundle
    private static final String ARG_CITY = "city";

    // Preferred: newInstance for EDIT mode
    public static AddCityFragment newInstance(City city) {
        AddCityFragment fragment = new AddCityFragment();
        Bundle args = new Bundle();
        args.putSerializable(ARG_CITY, city); // City must implement Serializable
        fragment.setArguments(args);
        return fragment;
    }

    // Empty constructor required
    public AddCityFragment() {}

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof CityDialogListener) {
            listener = (CityDialogListener) context;
        } else {
            throw new RuntimeException(context + " must implement CityDialogListener");
        }
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        View view = LayoutInflater.from(getContext()).inflate(R.layout.fragment_add_city, null);

        EditText editCity = view.findViewById(R.id.edit_text_city_text);
        EditText editProvince = view.findViewById(R.id.edit_text_province_text);

        // Check if we are editing
        City editTarget = null;
        Bundle args = getArguments();
        if (args != null) {
            editTarget = (City) args.getSerializable(ARG_CITY);
        }

        // Prefill if editing
        if (editTarget != null) {
            editCity.setText(editTarget.getName());
            editProvince.setText(editTarget.getProvince());
        }

        String title = (editTarget == null) ? "Add a city" : "Edit city";
        String positiveText = (editTarget == null) ? "Add" : "Save";

        City finalEditTarget = editTarget;

        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        return builder
                .setView(view)
                .setTitle(title)
                .setNegativeButton("Cancel", null)
                .setPositiveButton(positiveText, (dialog, which) -> {
                    String cityName = editCity.getText().toString().trim();
                    String provinceName = editProvince.getText().toString().trim();

                    if (finalEditTarget == null) {
                        // ADD mode
                        listener.addCity(new City(cityName, provinceName));
                    } else {
                        // EDIT mode (update existing object via setters)
                        finalEditTarget.setName(cityName);
                        finalEditTarget.setProvince(provinceName);
                        listener.refreshList();
                    }
                })
                .create();
    }
}
