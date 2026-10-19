package com.example.studybuddy;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

public class SessionAdapter extends BaseAdapter {

    public interface SessionActionListener {
        void onJoinToggle(StudySession session);
        void onShare(StudySession session);
        void onDelete(StudySession session);
    }

    private final Context context;
    private final SessionActionListener listener;
    private List<StudySession> sessions = new ArrayList<>();

    public SessionAdapter(Context context, SessionActionListener listener) {
        this.context = context;
        this.listener = listener;
    }

    public void setSessions(List<StudySession> sessions) {
        this.sessions = sessions;
        notifyDataSetChanged();
    }

    @Override
    public int getCount() { return sessions.size(); }

    @Override
    public StudySession getItem(int position) { return sessions.get(position); }

    @Override
    public long getItemId(int position) { return sessions.get(position).getId(); }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_session, parent, false);
            holder = new ViewHolder(convertView);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        StudySession s = getItem(position);
        holder.tvSubject.setText(s.getSubject());
        holder.tvDateTime.setText(context.getString(R.string.item_date_time, s.getDate(), s.getTime()));
        holder.tvLocation.setText(context.getString(R.string.item_location, s.getLocation()));
        holder.tvJoined.setVisibility(s.isJoined() ? View.VISIBLE : View.GONE);
        holder.btnJoin.setText(s.isJoined() ? R.string.leave : R.string.join);

        holder.btnJoin.setOnClickListener(v -> listener.onJoinToggle(s));
        holder.btnShare.setOnClickListener(v -> listener.onShare(s));
        convertView.setOnLongClickListener(v -> {
            listener.onDelete(s);
            return true;
        });
        return convertView;
    }

    static class ViewHolder {
        final TextView tvSubject, tvDateTime, tvLocation, tvJoined;
        final Button btnJoin, btnShare;

        ViewHolder(View v) {
            tvSubject = v.findViewById(R.id.tvSubject);
            tvDateTime = v.findViewById(R.id.tvDateTime);
            tvLocation = v.findViewById(R.id.tvLocation);
            tvJoined = v.findViewById(R.id.tvJoined);
            btnJoin = v.findViewById(R.id.btnJoin);
            btnShare = v.findViewById(R.id.btnShare);
        }
    }
}
