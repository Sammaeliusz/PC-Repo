#include "states.h"
/* Struktura pamięci
    |LCDAdr|LightAdr||0
    |KlawGPIOx8|KlawVal|7| +16
    |light_controll|light_value| +32
    |temp_controll|temp_value| +48
    |hum_controll|hum_value| +64
    || +80
    || +96
    || +112
    || +128
    || +144
    || +160
    || +176
    || +192
    || +208
    || +224
    || +240
*/
void idleState(struct machine* machina){
    //printf("Dummy state ;)");
}
void initState(struct machine* machina){
    bool error = false;
    wiringPiSetupGpio();
    int lcdI2C = wiringPiI2CSetup(0x27);
    int lightI2C = wiringPiI2CSetup(0x23);
    int tempI2C = wiringPiI2CSetup(0x99);
    int humI2C = wiringPiI2CSetup(0x99);
 
    if(lcdI2C == -1){
        error = true;
        printf("Problem with LCD\n");
    }else{
        machina->p_to_memory[0] = lcdI2C;
    }
    if(lightI2C == -1){
        error = true;
        printf("Problem with Light Sensor\n");
    }else{
        machina->p_to_memory[1] = lightI2C;
    }
    if(tempI2C == -1){
        error = true;
        printf("Problem with Temperature Sensor\n");
    }else{
        machina->p_to_memory[2] = tempI2C;
    }
    if(humI2C == -1){
        error = true;
        printf("Problem with Humidity Sensor\n");
    }else{
        machina->p_to_memory[3] = humI2C;
    }
    const int keyboardPins[8] = {17,27,22,23,24,12,13,16};
    for(int i=0; i<8; i++){
        pinMode(keyboardPins[i], i>3?INPUT:OUTPUT);
        machina->p_to_memory[i+16] = keyboardPins[i];
    }
    if(error){
        machina -> next_state = -1;
    }else{
        machina -> next_state = 2;
    }
}
void measureTempState(struct machine* machina)
{

    int tempI2C = machina->p_to_memory[2];
    if(machina->p_to_memory[48]==0){
        wiringPiI2CWrite(tempI2C, 0x99);
        clock_t *timer = malloc(sizeof(*timer));
        if (timer != NULL) {
            *timer = clock();
            machina->p_to_pointer_memory[1] = timer;
            machina->p_to_memory[48] = 1;
        }
    }else{
        clock_t time2 = clock();
        clock_t time1 = *(clock_t*)(machina->p_to_pointer_memory[1]);
        if((double)((time2-time1)/CLOCKS_PER_SEC)>0.2){
            uint16_t value = wiringPiI2CReadReg16(tempI2C, 0x99);
            machina->p_to_memory[49] = value;
            free(machina->p_to_pointer_memory[1]);
            machina->p_to_memory[48] = 0;
        }
    }
  
}
void measureLightState(struct machine *machina)
{
    int lightI2C = machina->p_to_memory[1];
    if(machina->p_to_memory[32]==0){
        wiringPiI2CWrite(lightI2C, 0x10);
        clock_t *timer = malloc(sizeof(*timer));
        if (timer != NULL) {
            *timer = clock();
            machina->p_to_pointer_memory[0] = timer;
            machina->p_to_memory[32] = 1;
        }
    }else{
        clock_t time2 = clock();
        clock_t time1 = *(clock_t*)(machina->p_to_pointer_memory[0]);
        if((double)((time2-time1)/CLOCKS_PER_SEC)>0.2){
            uint16_t value = wiringPiI2CReadReg16(lightI2C, 0x00);
            machina->p_to_memory[33]=(((value & 0xFF) << 8) | (value >> 8))/1.2;
            free(machina->p_to_pointer_memory[0]);
	    machina->p_to_pointer_memory[48] = 0;
        }
    }
}
void measureHumState(struct machine* machina){
    int humI2C = machina->p_to_memory[3];
    if(machina->p_to_memory[64]==0){
        wiringPiI2CWrite(humI2C, 0x99);
        clock_t *timer = malloc(sizeof(*timer));
        if (timer != NULL) {
            *timer = clock();
            machina->p_to_pointer_memory[2] = timer;
            machina->p_to_memory[64] = 1;
        }
    }else{
        clock_t time2 = clock();
        clock_t time1 = *(clock_t*)(machina->p_to_pointer_memory[2]);
        if((double)((time2-time1)/CLOCKS_PER_SEC)>0.2){
            uint16_t value = wiringPiI2CReadReg16(humI2C, 0x99);
            machina->p_to_memory[65] = value;
            free(machina->p_to_pointer_memory[2]);
            machina->p_to_memory[64] = 0;
        }
    }
}
void checkKeyboard(struct machine *machina)
{
    //Pierwsze 4 piny to input a pozostałe output
    const char Map[16] = "*0#A123B456C789D";
    for(int i=0; i<4; i++){
        digitalWrite(machina->p_to_memory[16+5+i], HIGH);
        if(i>0){
            digitalWrite(machina->p_to_memory[16+4+i], LOW);
        }
        for(int j=0; j<4; j++){
            if(digitalRead(machina->p_to_memory[j])!=0){
                printf("%c",Map[4*j+i]);
                machina->p_to_memory[24] = Map[4*j+i];
                machina->p_to_interupt_memory[0] = 1;
            }
        }
    }
}
