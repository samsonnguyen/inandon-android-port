#pragma once
#include <stdint.h>
void hw_init(int mode);
void hw_point(int x, int y);
void hw_reset(void);
unsigned hw_candidates(uint16_t result[24], int count);
