#import <Foundation/Foundation.h>
#import <Flutter/Flutter.h>

@class FlutterWebRTCPlugin;

/// Picture in Picture cho video remote (iOS 15+).
/// RTCVideoTrack -> CMSampleBuffer -> AVSampleBufferDisplayLayer -> AVPictureInPictureController
/// Method channel: "FlutterWebRTC.Pip"
///   Dart -> native: isSupported, prepare, setTrack{trackId}, start, stop, dispose
///   native -> Dart: onPipEvent{event: willStart|didStart|willStop|didStop|restoreUserInterface|failedToStart, error?}
@interface FlutterRTCPipController : NSObject

- (instancetype _Nonnull)initWithMessenger:(NSObject<FlutterBinaryMessenger>* _Nonnull)messenger
                                    plugin:(FlutterWebRTCPlugin* _Nonnull)plugin;

@end
