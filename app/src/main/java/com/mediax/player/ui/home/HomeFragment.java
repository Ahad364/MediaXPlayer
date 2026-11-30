package com.mediax.player.ui.home;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.mediax.player.R;
import com.mediax.player.data.Result;
import com.mediax.player.databinding.FragmentHomeBinding;
import com.mediax.player.model.MediaSummary;
import com.mediax.player.utils.PermissionManager;
import com.mediax.player.viewmodel.MainViewModel;

/**
 * Home dashboard foundation showing real MediaStore counts and permission education state.
 */
public class HomeFragment extends Fragment {

    private FragmentHomeBinding binding;
    private MainViewModel viewModel;

    private final ActivityResultLauncher<String[]> mediaPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), result -> {
                if (viewModel != null) {
                    viewModel.refreshMediaSummary();
                }
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(MainViewModel.class);

        binding.btnGrantPermission.setOnClickListener(v -> requestMediaAccessWithEducation());

        viewModel.getMediaSummary().observe(getViewLifecycleOwner(), this::renderSummary);
        viewModel.observeFavoritesCount().observe(getViewLifecycleOwner(), count -> {
            int safeCount = count == null ? 0 : count;
            binding.tvFavoritesCount.setText(String.valueOf(safeCount));
        });
    }

    private void renderSummary(@NonNull Result<MediaSummary> result) {
        if (binding == null) {
            return;
        }
        if (result.isLoading()) {
            binding.progressBar.setVisibility(View.VISIBLE);
            binding.tvStatusMessage.setText(R.string.status_scanning_library);
            return;
        }

        binding.progressBar.setVisibility(View.GONE);
        if (result.isError()) {
            binding.tvStatusMessage.setText(result.getErrorMessage());
            return;
        }

        MediaSummary summary = result.getData();
        if (summary == null || !summary.hasMediaPermission()) {
            binding.cardPermissionEducation.setVisibility(View.VISIBLE);
            binding.tvVideoCount.setText("0");
            binding.tvAudioCount.setText("0");
            binding.tvStatusMessage.setText(R.string.permission_media_rationale_short);
        } else {
            binding.cardPermissionEducation.setVisibility(View.GONE);
            binding.tvVideoCount.setText(String.valueOf(summary.getVideoCount()));
            binding.tvAudioCount.setText(String.valueOf(summary.getAudioCount()));
            binding.tvStatusMessage.setText(R.string.status_library_ready);
        }
    }

    private void requestMediaAccessWithEducation() {
        String[] required = PermissionManager.getRequiredMediaPermissions();
        if (PermissionManager.shouldShowMediaRationale(requireActivity())) {
            new MaterialAlertDialogBuilder(requireContext())
                    .setTitle(R.string.permission_education_title)
                    .setMessage(R.string.permission_education_body)
                    .setPositiveButton(R.string.action_continue, (d, w) -> mediaPermissionLauncher.launch(required))
                    .setNegativeButton(android.R.string.cancel, null)
                    .show();
        } else {
            mediaPermissionLauncher.launch(required);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
