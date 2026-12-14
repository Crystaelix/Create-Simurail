package com.crystaelix.simurail.compat.ip_revamped;

import com.crystaelix.simurail.api.track.TrackSegments;

public class SimurailIPRevampedCompat {

	public static void onCommonSetupLate() {
		TrackSegments.addSegmentReader("ipa_projected", IPRProjectedTrackSegment::read);
		TrackSegments.addSegmentFinder(IPRProjectedTrackSegmentFinder.INSTANCE, -1000);
	}
}
