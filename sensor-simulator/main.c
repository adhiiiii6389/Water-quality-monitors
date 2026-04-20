#include <curl/curl.h>
#include <math.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <time.h>
#include <unistd.h>

#define API_BASE "http://localhost:8080/api/v1"
#define NUM_SENSORS 6
#define INTERVAL_SECONDS 10

typedef struct {
    int lineId;
    int sensorId;
    char type[20];
} SensorConfig;

static const SensorConfig sensors[NUM_SENSORS] = {
    {1, 1, "pH"}, {1, 2, "Turbidity"}, {1, 3, "Conductivity"},
    {2, 4, "pH"}, {2, 5, "Turbidity"}, {2, 6, "Conductivity"}
};

static double gaussian_noise(double mean, double stddev) {
    double u1 = ((double)rand() + 1.0) / ((double)RAND_MAX + 2.0);
    double u2 = ((double)rand() + 1.0) / ((double)RAND_MAX + 2.0);
    double z0 = sqrt(-2.0 * log(u1)) * cos(2.0 * M_PI * u2);
    return mean + z0 * stddev;
}

static double clamp_double(double value, double min, double max) {
    if (value < min) {
        return min;
    }
    if (value > max) {
        return max;
    }
    return value;
}

static void generate_reading(const SensorConfig *sensor, int readingIndex, double *ph, double *turbidity, double *conductivity) {
    double wave = sin(readingIndex / 6.0);
    *ph = clamp_double(gaussian_noise(7.4 + (wave * 0.25), 0.35), 4.0, 10.0);
    *turbidity = clamp_double(gaussian_noise(25.0 + (wave * 6.0), 8.0), 0.0, 200.0);
    *conductivity = clamp_double(gaussian_noise(220.0 + (wave * 35.0), 45.0), 0.0, 1000.0);

    if (readingIndex % 20 == 0) {
        *ph += (readingIndex % 2 == 0) ? 2.1 : -2.1;
    }
    if (readingIndex % 15 == 0) {
        *turbidity += 35.0;
    }
    if (readingIndex % 25 == 0) {
        *conductivity += 350.0;
    }

    if (strcmp(sensor->type, "pH") == 0) {
        *ph = clamp_double(*ph, 4.0, 10.0);
    }
    if (strcmp(sensor->type, "Turbidity") == 0) {
        *turbidity = clamp_double(*turbidity, 0.0, 200.0);
    }
    if (strcmp(sensor->type, "Conductivity") == 0) {
        *conductivity = clamp_double(*conductivity, 0.0, 1000.0);
    }
}

static void format_timestamp(char *buffer, size_t length) {
    time_t now = time(NULL);
    struct tm tm_now;
    localtime_r(&now, &tm_now);
    strftime(buffer, length, "%Y-%m-%d %H:%M:%S", &tm_now);
}

static CURLcode post_reading(const SensorConfig *sensor, double ph, double turbidity, double conductivity, long *httpCode) {
    CURL *curl = curl_easy_init();
    if (!curl) {
        return CURLE_FAILED_INIT;
    }

    char url[256];
    snprintf(url, sizeof(url), "%s/lines/%d/readings", API_BASE, sensor->lineId);

    char payload[256];
    snprintf(payload, sizeof(payload), "{\"sensorId\":%d,\"ph\":%.2f,\"turbidity\":%.2f,\"conductivity\":%.2f}",
             sensor->sensorId, ph, turbidity, conductivity);

    struct curl_slist *headers = NULL;
    headers = curl_slist_append(headers, "Content-Type: application/json");

    curl_easy_setopt(curl, CURLOPT_URL, url);
    curl_easy_setopt(curl, CURLOPT_HTTPHEADER, headers);
    curl_easy_setopt(curl, CURLOPT_POST, 1L);
    curl_easy_setopt(curl, CURLOPT_POSTFIELDS, payload);
    curl_easy_setopt(curl, CURLOPT_TIMEOUT, 10L);

    CURLcode result = curl_easy_perform(curl);
    if (result == CURLE_OK) {
        curl_easy_getinfo(curl, CURLINFO_RESPONSE_CODE, httpCode);
    } else {
        *httpCode = 0;
    }

    curl_slist_free_all(headers);
    curl_easy_cleanup(curl);
    return result;
}

int main(void) {
    srand((unsigned int)time(NULL));
    curl_global_init(CURL_GLOBAL_ALL);

    int readingIndex = 1;
    while (1) {
        for (size_t i = 0; i < NUM_SENSORS; i++) {
            double ph = 0.0;
            double turbidity = 0.0;
            double conductivity = 0.0;
            generate_reading(&sensors[i], readingIndex, &ph, &turbidity, &conductivity);

            long httpCode = 0;
            CURLcode result = post_reading(&sensors[i], ph, turbidity, conductivity, &httpCode);

            char timestamp[32];
            format_timestamp(timestamp, sizeof(timestamp));
            printf("[%s] Line %d | Sensor %d | pH=%.2f | Turb=%.2f | Cond=%.2f | HTTP=%ld | CURL=%d\n",
                   timestamp, sensors[i].lineId, sensors[i].sensorId, ph, turbidity, conductivity, httpCode, (int)result);
            fflush(stdout);
        }

        readingIndex++;
        sleep(INTERVAL_SECONDS);
    }

    curl_global_cleanup();
    return 0;
}
