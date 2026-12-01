package com.mediax.player.ui.tools;
import android.content.Intent;
import android.os.Bundle;
import android.view.*;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.mediax.player.R;
import com.mediax.player.adapter.SimpleGroupAdapter;
import com.mediax.player.databinding.FragmentToolsHubBinding;
import com.mediax.player.ui.music.EqualizerActivity;
import com.mediax.player.ui.settings.PlaybackStatsActivity;
import java.util.*;
public class ToolsHubFragment extends Fragment {
    private FragmentToolsHubBinding binding;
    @Nullable @Override public View onCreateView(@NonNull LayoutInflater i, @Nullable ViewGroup c, @Nullable Bundle b) { binding = FragmentToolsHubBinding.inflate(i, c, false); return binding.getRoot(); }
    @Override public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        List<SimpleGroupAdapter.GroupRow> tools = Arrays.asList(
            new SimpleGroupAdapter.GroupRow(1, getString(R.string.title_equalizer), getString(R.string.tool_eq_ready), R.drawable.ic_equalizer),
            new SimpleGroupAdapter.GroupRow(2, getString(R.string.title_playback_stats), getString(R.string.tool_stats_ready), R.drawable.ic_bar_chart),
            new SimpleGroupAdapter.GroupRow(3, getString(R.string.tool_wifi_share), getString(R.string.tool_phase_7), R.drawable.ic_share),
            new SimpleGroupAdapter.GroupRow(4, getString(R.string.tool_private_vault), getString(R.string.tool_phase_8), R.drawable.ic_shield),
            new SimpleGroupAdapter.GroupRow(5, getString(R.string.tool_video_to_audio), getString(R.string.tool_phase_9), R.drawable.ic_tune),
            new SimpleGroupAdapter.GroupRow(6, getString(R.string.tool_network_cast), getString(R.string.tool_phase_10), R.drawable.ic_cast));
        SimpleGroupAdapter adapter = new SimpleGroupAdapter(row -> {
            if (row.id == 1) startActivity(new Intent(requireContext(), EqualizerActivity.class));
            else if (row.id == 2) startActivity(new Intent(requireContext(), PlaybackStatsActivity.class));
            else new MaterialAlertDialogBuilder(requireContext()).setTitle(row.title).setMessage(row.subtitle + "\n\n" + getString(R.string.tool_roadmap_note)).setPositiveButton(android.R.string.ok, null).show();
        });
        binding.rvTools.setLayoutManager(new LinearLayoutManager(requireContext())); binding.rvTools.setAdapter(adapter); adapter.submitRows(tools);
    }
    @Override public void onDestroyView() { super.onDestroyView(); binding = null; }
}
