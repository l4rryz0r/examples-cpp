#pragma once

#include <cstddef>
#include <string>

namespace horizon {

struct SkyCycleSample {
    float skyTop[3]{};
    float skyBottom[3]{};
    float cloudsTop[3]{};
    float cloudsBottom[3]{};
    float sun[3]{};
    bool hasSun = false;
    float skyBlendCoef = 1.f;
};

bool LoadSkyCycleFromJsonFile(const std::string& pathUtf8);
bool SampleSkyCycleByMinutesToday(float minutesToday, SkyCycleSample& out);
bool SampleSkyCycleByHour(float hourOfDay, SkyCycleSample& out);
float SkyBlendCoefForUniform(float rawBlendLerp);
void ClearSkyCycleData();

}
