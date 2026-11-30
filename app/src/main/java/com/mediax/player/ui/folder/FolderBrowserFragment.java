package com.mediax.player.ui.folder;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.mediax.player.R;
import com.mediax.player.adapter.FolderAdapter;
import com.mediax.player.data.Result;
import com.mediax.player.databinding.FragmentFolderBrowserBinding;
import com.mediax.player.model.FolderItem;
import com.mediax.player.utils.PermissionManager;
import com.mediax.player.utils.TimeFormatter;
import com.mediax.player.viewmodel.MainViewModel;

import java.util.List;

public class FolderBrowserFragment extends Fragment {

    private FragmentFolderBrowserBinding binding;
    private MainViewModel viewModel;
    private FolderAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentFolderBrowserBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(MainViewModel.class);

        adapter = new FolderAdapter(this::showFolderDetails);
        binding.rvFolders.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvFolders.setAdapter(adapter);
        binding.swipeRefresh.setOnRefreshListener(() -> viewModel.refreshMediaSummary());

        viewModel.getFolders().observe(getViewLifecycleOwner(), this::renderFolders);
    }

    private void renderFolders(@NonNull Result<List<FolderItem>> result) {
        if (binding == null) return;
        binding.swipeRefresh.setRefreshing(result.isLoading());

        List<FolderItem> items = result.getData();
        if (items == null || items.isEmpty()) {
            binding.rvFolders.setVisibility(View.GONE);
            binding.tvEmptyState.setVisibility(View.VISIBLE);
            binding.tvEmptyState.setText(PermissionManager.hasAnyMediaPermission(requireContext())
                    ? R.string.empty_folders_message
                    : R.string.permission_media_rationale_short);
        } else {
            binding.tvEmptyState.setVisibility(View.GONE);
            binding.rvFolders.setVisibility(View.VISIBLE);
            adapter.submitList(items);
        }
    }

    private void showFolderDetails(@NonNull FolderItem folder) {
        String msg = getString(
                R.string.folder_detail_format,
                folder.videoCount,
                folder.audioCount,
                TimeFormatter.formatFileSize(folder.totalSizeBytes)
        );
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(folder.name)
                .setMessage(msg)
                .setPositiveButton(android.R.string.ok, null)
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
