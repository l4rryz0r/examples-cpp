#include "horizon/SkyCycleGradient.h"

#include <cmath>
#include <cstdio>
#include <string>

#ifndef HORIZON_SKYCYCLE_JSON_PATH
#define HORIZON_SKYCYCLE_JSON_PATH "data/skycycle.json"
#endif

int main(int argc, char** argv) {
    std::string path = HORIZON_SKYCYCLE_JSON_PATH;
    if (argc > 1)
        path = argv[1];

    if (!horizon::LoadSkyCycleFromJsonFile(path)) {
        std::fprintf(stderr, "Не удалось загрузить JSON: %s\n", path.c_str());
        return 1;
    }

    const float hours[] = { 6.f, 12.f, 18.f, 22.5f };
    for (float h : hours) {
        horizon::SkyCycleSample s{};
        if (!horizon::SampleSkyCycleByHour(h, s))
            continue;
        std::printf("t=%.2f h  skyTop=(%.3f,%.3f,%.3f) skyBot=(%.3f,%.3f,%.3f) blend=%.3f\n",
                    h,
                    s.skyTop[0], s.skyTop[1], s.skyTop[2],
                    s.skyBottom[0], s.skyBottom[1], s.skyBottom[2],
                    s.skyBlendCoef);
    }
    return 0;
}
