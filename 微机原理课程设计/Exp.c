extern void outportb(unsigned int, char);
extern char inportb(unsigned int);

#define u8  unsigned char
#define u16 unsigned int

// 8250 Port Definitions 
#define RHR         0x240
#define THR         0x240       
#define DLL         0x240
#define DLM         0x241
#define ISR         0x242
#define LCR         0x243
#define LSR         0x245

// 8253 Port Definitions 
#define T0_ADDR     0x260       
#define T1_ADDR     0x261       
#define COM_8253    0x263       

// 8255 Port Definitions 
#define PORT_C      0x252       
#define COM_8255    0x253       

// Original C Major Pitch Definitions 
#define P_0         0           
#define P_L3        3039
#define P_L4        2865
#define P_L5        2551
#define P_L6        2272
#define P_L7        2024
#define P_M1        1912
#define P_M2        1739
#define P_M3        1517
#define P_M4        1432
#define P_M5        1275
#define P_M6        1136
#define P_M7        1012
#define P_H1        956
#define P_H2        869
#define P_H3        758
#define P_H4        716
#define P_H5        637
#define P_H6        568
#define P_H7        506

// Beat Definitions 
#define B_1_0       62500       
#define B_0_5       31250
#define B_0_375     23438       
#define B_0_25      15625
#define B_0_125      7813      
#define B_GAP       3125        // Silence gap

typedef struct {
    u16 pitch;
    u16 beat;
} Note;

// Canon Melody Data (Stored in C Major counts)
/*Note canon_melody[] = {
    {P_M1, B_0_5}, {P_M1, B_0_5}, {P_M5, B_0_5}, {P_M5, B_0_5}, 
    {P_M6, B_0_5}, {P_M6, B_0_5}, {P_M5, B_1_0},
    {P_M4, B_0_5}, {P_M4, B_0_5}, {P_M3, B_0_5}, {P_M3, B_0_5}, 
    {P_M2, B_0_5}, {P_M2, B_0_5}, {P_M1, B_1_0},
    {P_M5, B_0_5}, {P_M5, B_0_5}, {P_M4, B_0_5}, {P_M4, B_0_5}, 
    {P_M3, B_0_5}, {P_M3, B_0_5}, {P_M2, B_1_0},
    {P_M5, B_0_5}, {P_M5, B_0_5}, {P_M4, B_0_5}, {P_M4, B_0_5}, 
    {P_M3, B_0_5}, {P_M3, B_0_5}, {P_M2, B_1_0} 
};*/

Note canon_melody[] = {
	/*
    {P_M1, B_0_5}, {P_M1, B_0_5}, {P_M5, B_0_5}, {P_M5, B_0_5}, 
    {P_M6, B_0_5}, {P_M6, B_0_5}, {P_M5, B_1_0},
    {P_M4, B_0_5}, {P_M4, B_0_5}, {P_M3, B_0_5}, {P_M3, B_0_5}, 
    {P_M2, B_0_5}, {P_M2, B_0_5}, {P_M1, B_1_0},
    {P_M5, B_0_5}, {P_M5, B_0_5}, {P_M4, B_0_5}, {P_M4, B_0_5}, 
    {P_M3, B_0_5}, {P_M3, B_0_5}, {P_M2, B_1_0},
    {P_M5, B_0_5}, {P_M5, B_0_5}, {P_M4, B_0_5}, {P_M4, B_0_5}, 
    {P_M3, B_0_5}, {P_M3, B_0_5}, {P_M2, B_1_0} 
    
    {P_H2, B_0_5}, {P_H1, B_0_25}, {P_M7, B_0_5}, {P_H1, B_0_25},
    {P_H2, B_0_375}, {P_H3, B_0_125}, {P_H2, B_0_25}, {P_H1, B_0_375+B_0_375},
    {P_H2, B_0_5}, {P_H1, B_0_25}, {P_M7, B_0_5}, {P_H1, B_0_25},
    {P_H2, B_0_375}, {P_H3, B_0_125}, {P_H2, B_0_25}, {P_H1, B_0_375+B_0_375},*/
    
    
    {P_M3, B_0_5}, {P_M3, B_0_25}, {P_M5, B_0_25}, {P_M6, B_0_25}, {P_H1, B_0_25}, {P_H1, B_0_25}, {P_M6, B_0_25}, {P_M5, B_0_5}, {P_M5, B_0_25}, {P_M6, B_0_25}, {P_M5, B_1_0},
    {P_M3, B_0_5}, {P_M3, B_0_25}, {P_M5, B_0_25}, {P_M6, B_0_25}, {P_H1, B_0_25}, {P_H1, B_0_25}, {P_M6, B_0_25}, {P_M5, B_0_5}, {P_M5, B_0_25}, {P_M6, B_0_25}, {P_M5, B_1_0},
    {P_M5, B_0_5}, {P_M5, B_0_5}, {P_M5, B_0_5}, {P_M3, B_0_25}, {P_M5, B_0_25}, {P_M6, B_0_5}, {P_M6, B_0_5}, {P_M5, B_1_0},
    {P_M3, B_0_5}, {P_M2, B_0_25}, {P_M3, B_0_25}, {P_M5, B_0_5}, {P_M3, B_0_25}, {P_M2, B_0_25}, {P_M1, B_0_5}, {P_M1, B_0_25}, {P_M2, B_0_25}, {P_M1, B_0_5},
    {P_M3, B_0_25}, {P_M2, B_0_25}, {P_M1, B_0_25}, {P_M3, B_0_25}, {P_M2, B_0_375+B_0_375}, {P_M3, B_0_25}, {P_M5, B_0_5}, {P_M6, B_0_25}, {P_H1, B_0_25}, {P_M5, B_1_0},
    {P_M2, B_0_5}, {P_M3, B_0_25}, {P_M5, B_0_25}, {P_M2, B_0_25}, {P_M3, B_0_25}, {P_M1, B_0_25}, {P_L6, B_0_25}, {P_L5, B_1_0}, {P_L6, B_0_5}, {P_M1, B_0_5},
    {P_M2, B_0_375+B_0_375}, {P_M3, B_0_25}, {P_M1, B_0_25}, {P_M2, B_0_5}, {P_M1, B_0_25}, {P_L6, B_0_25}, {P_L5, B_1_0}, {P_L5, B_1_0},
    
    
    
};


void Init8250()
{
    outportb(ISR, 0x06);
    outportb(LCR, 0x83);        
    outportb(DLL, 40);          
    outportb(DLM, 0x00);
    outportb(LCR, 0x1B);        
}

u8 Is_Data_Ready()
{
    return (inportb(LSR) & 0x01);
}

u8 Receive_Byte()
{
    while (!Is_Data_Ready()) {;}
    return inportb(RHR);
}

void Send_Byte(u8 data)
{
    while ((inportb(LSR) & 0x20) == 0) {;}
    outportb(THR, data);
}

void Update_PC_UI(u8 key_id)
{
    Send_Byte(0x55);
    Send_Byte(0xAA);
    Send_Byte(key_id);
}

// Convert ASCII Letter to standard Key ID (1-21)
u8 LetterToKeyID(u8 key)
{
    switch(key) {
        // Low octave
        case 'z': case 'Z': return 1;
        case 'x': case 'X': return 2;
        case 'c': case 'C': return 3;
        case 'v': case 'V': return 4;
        case 'b': case 'B': return 5;
        case 'n': case 'N': return 6;
        case 'm': case 'M': return 7;
        // Mid octave
        case 'a': case 'A': return 8;
        case 's': case 'S': return 9;
        case 'd': case 'D': return 10;
        case 'f': case 'F': return 11;
        case 'g': case 'G': return 12;
        case 'h': case 'H': return 13;
        case 'j': case 'J': return 14;
        // High octave
        case 'q': case 'Q': return 15;
        case 'w': case 'W': return 16;
        case 'e': case 'E': return 17;
        case 'r': case 'R': return 18;
        case 't': case 'T': return 19;
        case 'y': case 'Y': return 20;
        case 'u': case 'U': return 21;
        default: return 0; // Invalid key
    }
}

// Convert Key ID to Timer Pitch based on current mode (C or D Major)
u16 KeyIDToPitch(u8 key_id, u8 mode)
{
    if (mode == 'C' || mode == 'c') 
    {
        switch(key_id) {
            case 1: return 3816; case 2: return 3484; case 3: return 3039;
            case 4: return 2865; case 5: return 2551; case 6: return 2272; case 7: return 2024;
            case 8: return 1912; case 9: return 1739; case 10: return 1517;
            case 11: return 1432; case 12: return 1275; case 13: return 1136; case 14: return 1012;
            case 15: return 956; case 16: return 869; case 17: return 758;
            case 18: return 716; case 19: return 637; case 20: return 568; case 21: return 506;
            default: return 0;
        }
    } 
    else if (mode == 'D' || mode == 'd') 
    {
        switch(key_id) {
            case 1: return 3405; case 2: return 3034; case 3: return 2703;
            case 4: return 2551; case 5: return 2273; case 6: return 2025; case 7: return 1804;
            case 8: return 1703; case 9: return 1517; case 10: return 1351;
            case 11: return 1276; case 12: return 1136; case 13: return 1012; case 14: return 902;
            case 15: return 851;  case 16: return 758;  case 17: return 676;
            case 18: return 638;  case 19: return 568;  case 20: return 506;  case 21: return 451;
            default: return 0;
        }
    }
    return 0;
}

// Map the fixed C-Major pitch values back to UI Key ID (1-21)
u8 PitchToKeyID(u16 pitch)
{
    switch(pitch) {
        case 3816: return 1; case 3484: return 2; case 3039: return 3;
        case 2865: return 4; case 2551: return 5; case 2272: return 6; case 2024: return 7;
        case 1912: return 8; case 1739: return 9; case 1517: return 10;
        case 1432: return 11; case 1275: return 12; case 1136: return 13; case 1012: return 14;
        case 956: return 15; case 869: return 16; case 758: return 17;
        case 716: return 18; case 637: return 19; case 568: return 20; case 506: return 21;
        default: return 0;
    }
}

void HardwareDelay(u16 beat_count)
{
    u8 low_byte, high_byte;
    u16 current_beat;
    
    outportb(COM_8253, 0x70);
    outportb(T1_ADDR, beat_count & 0xFF);
    outportb(T1_ADDR, beat_count >> 8);

    while (1)
    {
        outportb(COM_8253, 0x40); 
        low_byte = inportb(T1_ADDR);
        high_byte = inportb(T1_ADDR);
        current_beat = (high_byte << 8) | low_byte;

        if (current_beat == 0 || current_beat > beat_count) break;
    }
}

void AutoPlayCanon(u8 current_mode)
{
    int i;
    int len = sizeof(canon_melody) / sizeof(Note);
    u8 ui_key;
    u16 actual_pitch;

    outportb(PORT_C, 0x01); 

    for (i = 0; i < len; i++) 
    {
        if (Is_Data_Ready()) 
        {
            goto cleanup_and_exit; 
        }

        if (canon_melody[i].pitch == P_0) 
        {
            outportb(COM_8253, 0x36); 
            Update_PC_UI(0x00); 
        } 
        else 
        {
            // Strictly enforce transposition using current_mode
            ui_key = PitchToKeyID(canon_melody[i].pitch);
            actual_pitch = KeyIDToPitch(ui_key, current_mode);

            outportb(COM_8253, 0x36);
            outportb(T0_ADDR, actual_pitch & 0xFF);
            outportb(T0_ADDR, actual_pitch >> 8);

            Update_PC_UI(ui_key-1); 
        }

        HardwareDelay(canon_melody[i].beat);

        outportb(COM_8253, 0x36);
        Update_PC_UI(0x00);
        HardwareDelay(B_GAP); 
    }

cleanup_and_exit:
    outportb(PORT_C, 0x00);
    Update_PC_UI(0x00); 
    
    while (Is_Data_Ready()) 
    {
        inportb(RHR);
    }
}

void main()
{
    u8 byte1, byte2, cmd, key_id;
    u16 pitch_val;
    u16 beat_val = B_0_5;       
    u8 current_mode = 'C';      // System boots into C Major by default

    Init8250();

    outportb(COM_8255, 0x80);
    outportb(PORT_C, 0x00);     

    outportb(COM_8253, 0x36);   
    outportb(COM_8253, 0x70);   

    while (1)
    {
        byte1 = Receive_Byte();
        key_id = 0; 
        
        // Hybrid State Machine: Supports both 3-byte UI protocol and 1-byte raw ASCII
        if (byte1 == 0x55) 
        {
            // UI Protocol flow
            byte2 = Receive_Byte();
            if (byte2 != 0xAA) continue; 
            cmd = Receive_Byte();
        } 
        else 
        {
            // Raw Terminal ASCII flow
            cmd = byte1;
        }

        // Global Command Execution
        if (cmd == 'p' || cmd == 'P')
        {
            AutoPlayCanon(current_mode);
            continue; 
        }
        else if (cmd == 'c' || cmd == 'C')
        {
            current_mode = 'C';
            continue;
        }
        else if (cmd == 'd' || cmd == 'D')
        {
            current_mode = 'D';
            continue;
        }
        else if (cmd >= 1 && cmd <= 21) 
        {
            // Numeric Input from UI Protocol
            key_id = cmd;
        }
        else 
        {
            // Letter Input from ASCII Terminal
            key_id = LetterToKeyID(cmd);
        }

        // Valid Key Processing (Ensures strict C/D mode isolation)
        if (key_id >= 1 && key_id <= 21) 
        {
            pitch_val = KeyIDToPitch(key_id, current_mode);
            if (pitch_val == 0) continue; 

            // Play pitch based on current transposed frequency
            outportb(COM_8253, 0x36);
            outportb(T0_ADDR, pitch_val & 0xFF);
            outportb(T0_ADDR, pitch_val >> 8);
            
            outportb(PORT_C, 0x01);
            
            // Send exact key_id to UI to update screen correctly
            Update_PC_UI(key_id-1);

            HardwareDelay(beat_val);

            // Hardware Mute
            outportb(COM_8253, 0x36); 
            HardwareDelay(B_GAP);
            outportb(PORT_C, 0x00);

            // Restore UI key graphic
            Update_PC_UI(0x00);

            // Flush buffer
            while (Is_Data_Ready()) 
            {
                inportb(RHR);
            }
        }
    }
}
