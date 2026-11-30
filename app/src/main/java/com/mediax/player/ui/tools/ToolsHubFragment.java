package com.mediax.player.ui.tools;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.mediax.player.R;
import com.mediax.player.adapter.SimpleGroupAdapter;
import com.mediax.player.databinding.FragmentToolsHubBinding;

import java.util.Arrays;
import java.util.List;

public class ToolsHubFragment extends Fragment {

    private FragmentToolsHubBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentToolsHubBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        List<SimpleGroupAdapter.GroupRow> tools = Arrays.asList(
                new SimpleGroupAdapter.GroupRow(getString(R.string.tool_wifi_share), getString(R.string.tool_phase_7), R.drawable.ic_share),
                new SimpleGroupAdapter.GroupRow(getString(R.string.tool_private_vault), getString(R.string.tool_phase_8), R.drawable.ic_shield),
                new SimpleGroupAdapter.GroupRow(getString(R.string.tool_video_to_audio), getString(R.string.tool_phase_9), R.drawable.ic_tune),
                new SimpleGroupAdapter.GroupRow(getString(R.string.tool_video_compressor), getString(R.string.tool_phase_9), R.drawable.ic_nav_video),
                new SimpleGroupAdapter.GroupRow(getString(R.string.tool_network_cast), getString(R.string.tool_phase_10), R.drawable.ic_cast)
        );

        SimpleGroupAdapter adapter = new SimpleGroupAdapter(row ->
                new MaterialAlertDialogBuilder(requireContext())
                        .setTitle(row.title)
                        .setMessage(row.subtitle + "\n\n" + getString(R.string.tool_roadmap_note))
                        .setPositiveButton(android.R.string.ok, null)
                        .show()
        );
        binding.rvTools.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvTools.setAdapter(adapter);
        adapter.submitRows(tools);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
