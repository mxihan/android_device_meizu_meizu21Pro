// SPDX-License-Identifier: Apache-2.0

#include <fcntl.h>

#include <aidl/android/hardware/power/Mode.h>
#include <android-base/file.h>
#include <android-base/logging.h>
#include <android-base/unique_fd.h>

namespace aidl::android::hardware::power::impl {

namespace {
constexpr char kTouchGameActive[] = "/sys/devices/platform/main_touch.0/touch_game_active";
}

bool isDeviceSpecificModeSupported(Mode type, bool* supported) {
    if (type != Mode::GAME) {
        return false;
    }

    *supported = true;
    return true;
}

bool setDeviceSpecificMode(Mode type, bool enabled) {
    if (type != Mode::GAME) {
        return false;
    }

    ::android::base::unique_fd fd(TEMP_FAILURE_RETRY(open(kTouchGameActive, O_WRONLY | O_CLOEXEC)));
    if (fd < 0 || !::android::base::WriteStringToFd(enabled ? "1" : "0", fd)) {
        PLOG(WARNING) << "Could not update the Meizu touch game state";
    }
    return true;
}

}  // namespace aidl::android::hardware::power::impl
