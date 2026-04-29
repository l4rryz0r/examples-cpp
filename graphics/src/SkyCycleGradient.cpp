#include "horizon/SkyCycleGradient.h"

#include <nlohmann/json.hpp>

#include <algorithm>
#include <array>
#include <cmath>
#include <cstdint>
#include <fstream>
#include <iterator>
#include <string>

namespace horizon {

namespace {

using nlohmann::json;

struct Keyframe {
    float skyTop[3]{};
    float skyBottom[3]{};
    float cloudsTop[3]{};
    float cloudsBottom[3]{};
    float sun[3]{};
    float blend = 1.f;
    bool hasSun = false;
};

std::array<Keyframe, 24> g_keyframes{};
std::array<bool, 24> g_slotFilled{};
bool g_loaded = false;

float Lerp(float a, float b, float t) {
    return a + (b - a) * t;
}

void LerpRgb(const float a[3], const float b[3], float t, float out[3]) {
    for (int i = 0; i < 3; ++i)
        out[i] = Lerp(a[i], b[i], t);
}

bool ReadRgb(const json& o, const char* key, float out[3]) {
    if (!o.contains(key) || !o[key].is_array() || o[key].size() < 3)
        return false;
    out[0] = o[key][0].get<float>();
    out[1] = o[key][1].get<float>();
    out[2] = o[key][2].get<float>();
    return true;
}

bool ParseFromArray(const json& arr) {
    if (!arr.is_array())
        return false;
    g_keyframes = {};
    g_slotFilled = {};
    for (const auto& el : arr) {
        if (!el.is_object() || !el.contains("hour"))
            continue;
        int h = el["hour"].get<int>();
        if (h < 0 || h > 23)
            continue;
        Keyframe k{};
        if (!ReadRgb(el, "skyTopColor", k.skyTop))
            continue;
        if (!ReadRgb(el, "skyBottomColor", k.skyBottom))
            continue;
        if (!ReadRgb(el, "cloudsTopColor", k.cloudsTop))
            std::copy(k.skyTop, k.skyTop + 3, k.cloudsTop);
        if (!ReadRgb(el, "cloudsBottomColor", k.cloudsBottom))
            std::copy(k.skyBottom, k.skyBottom + 3, k.cloudsBottom);
        k.hasSun = ReadRgb(el, "sunColor", k.sun);
        if (el.contains("m_skyBlendCoef") && el["m_skyBlendCoef"].is_number())
            k.blend = std::clamp(el["m_skyBlendCoef"].get<float>(), 0.f, 1.f);
        else
            k.blend = 1.f;
        g_keyframes[static_cast<size_t>(h)] = k;
        g_slotFilled[static_cast<size_t>(h)] = true;
    }
    return true;
}

int FindPrevFilled(int startHour) {
    for (int step = 0; step < 24; ++step) {
        const int hour = (startHour - step + 48) % 24;
        if (g_slotFilled[static_cast<size_t>(hour)])
            return hour;
    }
    return -1;
}

int FindNextFilled(int startHour) {
    for (int step = 0; step < 24; ++step) {
        const int hour = (startHour + step) % 24;
        if (g_slotFilled[static_cast<size_t>(hour)])
            return hour;
    }
    return -1;
}

bool ResolveFrame(float minutesToday, int& h0, int& h1, float& fracOut, float& blendLerpOut) {
    float hourF = minutesToday / 60.f;
    if (hourF >= 24.f)
        hourF = std::fmod(hourF, 24.f);
    if (hourF < 0.f)
        hourF = std::fmod(hourF, 24.f) + 24.f;

    const int hLow = static_cast<int>(std::floor(hourF)) % 24;
    const int hHigh = (hLow + 1) % 24;
    float frac = hourF - std::floor(hourF);

    h0 = g_slotFilled[static_cast<size_t>(hLow)] ? hLow : FindPrevFilled(hLow);
    h1 = g_slotFilled[static_cast<size_t>(hHigh)] ? hHigh : FindNextFilled(hHigh);
    if (h0 < 0 || h1 < 0)
        return false;
    if (h0 == h1)
        frac = 0.f;

    const Keyframe& a = g_keyframes[static_cast<size_t>(h0)];
    const Keyframe& b = g_keyframes[static_cast<size_t>(h1)];
    blendLerpOut = Lerp(a.blend, b.blend, frac);
    fracOut = frac;
    return true;
}

} // namespace

bool LoadSkyCycleFromJsonFile(const std::string& pathUtf8) {
    try {
        std::ifstream f(pathUtf8, std::ios::in | std::ios::binary);
        if (!f)
            return false;
        std::string content((std::istreambuf_iterator<char>(f)), std::istreambuf_iterator<char>());
        if (content.empty())
            return false;
        json arr = json::parse(content);
        if (!ParseFromArray(arr))
            return false;
        g_loaded = true;
        return true;
    } catch (...) {
        g_loaded = false;
        return false;
    }
}

void ClearSkyCycleData() {
    g_keyframes = {};
    g_slotFilled = {};
    g_loaded = false;
}

float SkyBlendCoefForUniform(float rawBlendLerp) {
    return std::clamp(rawBlendLerp, 0.35f, 2.5f);
}

bool SampleSkyCycleByMinutesToday(float minutesToday, SkyCycleSample& out) {
    if (!g_loaded)
        return false;
    int h0 = 0, h1 = 0;
    float frac = 0.f, wRaw = 0.f;
    if (!ResolveFrame(minutesToday, h0, h1, frac, wRaw))
        return false;

    const Keyframe& a = g_keyframes[static_cast<size_t>(h0)];
    const Keyframe& b = g_keyframes[static_cast<size_t>(h1)];

    LerpRgb(a.skyTop, b.skyTop, frac, out.skyTop);
    LerpRgb(a.skyBottom, b.skyBottom, frac, out.skyBottom);
    LerpRgb(a.cloudsTop, b.cloudsTop, frac, out.cloudsTop);
    LerpRgb(a.cloudsBottom, b.cloudsBottom, frac, out.cloudsBottom);
    out.hasSun = a.hasSun && b.hasSun;
    if (out.hasSun)
        LerpRgb(a.sun, b.sun, frac, out.sun);
    out.skyBlendCoef = SkyBlendCoefForUniform(wRaw);
    return true;
}

bool SampleSkyCycleByHour(float hourOfDay, SkyCycleSample& out) {
    float m = hourOfDay * 60.f;
    return SampleSkyCycleByMinutesToday(m, out);
}

}
