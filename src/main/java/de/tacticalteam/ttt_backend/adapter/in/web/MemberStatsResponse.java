package de.tacticalteam.ttt_backend.adapter.in.web;

import java.util.Map;

record MemberStatsResponse(Map<String, Long> stats, long totalMembers, long activeMembers) {
}
