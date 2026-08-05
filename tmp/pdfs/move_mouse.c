#include <ApplicationServices/ApplicationServices.h>

int main(void) {
    CGPoint point = CGPointMake(100, 100);
    CGEventRef event = CGEventCreateMouseEvent(
        NULL,
        kCGEventMouseMoved,
        point,
        kCGMouseButtonLeft
    );
    if (event == NULL) {
        return 1;
    }
    CGEventPost(kCGHIDEventTap, event);
    CFRelease(event);
    return 0;
}
