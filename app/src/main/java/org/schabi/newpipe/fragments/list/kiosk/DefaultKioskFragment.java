package org.schabi.newpipe.fragments.list.kiosk;

import android.os.Bundle;

import org.schabi.newpipe.error.ErrorInfo;
import org.schabi.newpipe.error.UserAction;
import org.schabi.newpipe.extractor.NewPipe;
import org.schabi.newpipe.extractor.ServiceList;
import org.schabi.newpipe.extractor.exceptions.ExtractionException;
import org.schabi.newpipe.extractor.kiosk.KioskList;
import org.schabi.newpipe.extractor.stream.StreamInfoItem;
import org.schabi.newpipe.extractor.stream.StreamType;
import org.schabi.newpipe.util.ServiceHelper;

import java.util.ArrayList;
import java.util.List;

public class DefaultKioskFragment extends KioskFragment {

    @Override
    public void onCreate(final Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (serviceId < 0) {
            updateSelectedDefaultKiosk();
        }

        kioskTranslatedName = "Главная";
        name = kioskTranslatedName;
    }

    @Override
    public void onResume() {
        super.onResume();

        if (serviceId != ServiceHelper.getSelectedServiceId(requireContext())) {
            if (currentWorker != null) {
                currentWorker.dispose();
            }

            updateSelectedDefaultKiosk();
            reloadContent();
        }
    }

    /**
     * YouTube X - Home feed filtering.
     */
    @Override
    protected List<StreamInfoItem> filterYtxItems(
            final List<StreamInfoItem> items) {

        if (serviceId != ServiceList.YouTube.getServiceId()) {
            return items;
        }

        final List<StreamInfoItem> videos = new ArrayList<>();

        for (final StreamInfoItem item : items) {
            if (item != null
                    && item.getStreamType() == StreamType.VIDEO_STREAM) {
                videos.add(item);
            }
        }

        return videos;
    }

    private void updateSelectedDefaultKiosk() {
        try {
            serviceId = ServiceHelper.getSelectedServiceId(requireContext());

            final KioskList kioskList =
                    NewPipe.getService(serviceId).getKioskList();

            kioskId = kioskList.getDefaultKioskId();

            url = kioskList.getListLinkHandlerFactoryByType(kioskId)
                    .fromId(kioskId).getUrl();

            kioskTranslatedName = "Главная";
            name = kioskTranslatedName;

            currentInfo = null;
            currentNextPage = null;

        } catch (final ExtractionException e) {
            showError(new ErrorInfo(e, UserAction.REQUESTED_KIOSK,
                    "Loading YouTube X home feed"));
        }
    }
}
