package com.mediax.player.ui.settings;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.mediax.player.BuildConfig;
import com.mediax.player.MediaXApplication;
import com.mediax.player.R;
import com.mediax.player.data.PreferenceManager;
import com.mediax.player.databinding.FragmentSettingsBinding;
import com.mediax.player.theme.ThemeRegistry;
import com.mediax.player.utils.PermissionManager;
import com.mediax.player.viewmodel.MainViewModel;

public class SettingsFragment extends Fragment {

    private FragmentSettingsBinding binding;
    private MainViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentSettingsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(MainViewModel.class);

        binding.cardThemes.setOnClickListener(v -> startActivity(new Intent(requireContext(), ThemesActivity.class)));
        binding.cardCustomization.setOnClickListener(v -> startActivity(new Intent(requireContext(), CustomizationActivity.class)));
        binding.cardAbout.setOnClickListener(v -> showAboutDialog());
        binding.cardResetCustomization.setOnClickListener(v -> confirmReset());
    }

    @Override
    public void onResume() {
        super.onResume();
        if (binding == null) return;
        PreferenceManager prefs = ((MediaXApplication) requireActivity().getApplication()).getPreferenceManager();
        ThemeRegistry.ThemeSpec spec = ThemeRegistry.findById(prefs.getSelectedThemeId());
        binding.tvActiveThemeSubtitle.setText(spec.displayName);
        binding.tvPermissionSubtitle.setText(PermissionManager.hasAnyMediaPermission(requireContext())
                ? R.string.status_permission_granted
                : R.string.status_permission_missing);
    }

    private void confirmReset() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.settings_reset_title)
                .setMessage(R.string.settings_reset_message)
                .setPositiveButton(R.string.action_reset, (d, w) -> {
                    viewModel.resetCustomization();
                    requireActivity().recreate();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void showAboutDialog() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.app_name)
                .setMessage(getString(R.string.about_body_format, BuildConfig.VERSION_NAME))
                .setPositiveButton(android.R.string.ok, null)
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
