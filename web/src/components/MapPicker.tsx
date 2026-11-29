import { APILoadingStatus, APIProvider, useApiLoadingStatus } from "@vis.gl/react-google-maps";
import { GoogleMap } from "./GoogleMap";
import { OsmMap, type MapPickerProps } from "./OsmMap";

// Google Maps when a key is set (VITE_GOOGLE_MAPS_API_KEY), else OpenStreetMap.
// If Google refuses the key (wrong site, billing off), the page falls back to OpenStreetMap too.
const KEY = import.meta.env.VITE_GOOGLE_MAPS_API_KEY;

export const MAP_HAS_SEARCH = Boolean(KEY);

export function MapPicker(props: MapPickerProps) {
  if (!KEY) return <OsmMap {...props} />;
  return (
    <APIProvider apiKey={KEY} region="NG">
      <GoogleOrOsm {...props} />
    </APIProvider>
  );
}

function GoogleOrOsm(props: MapPickerProps) {
  const status = useApiLoadingStatus();
  const failed = status === APILoadingStatus.AUTH_FAILURE || status === APILoadingStatus.FAILED;
  return failed ? <OsmMap {...props} /> : <GoogleMap {...props} />;
}
