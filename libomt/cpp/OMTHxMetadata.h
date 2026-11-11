/**
 * OMTHxMetadata.h - the OMT-HX per-frame number and the keyframe request.
 *
 * OMT-HX receivers tell a lost coded frame from a frame the source never made only by
 * <OMTHX Seq="N" />. Without it they fall back to the timestamp, and a camera that renders
 * unevenly looks like loss: every frame is then thrown away until the next keyframe.
 * Header-only and free of Android/socket includes so a host check can compile it.
 */
#ifndef OMT_HX_METADATA_H
#define OMT_HX_METADATA_H

#include <cstdint>
#include <string>

#include "OMTProtocol.h"

namespace omt {

/// What OMT-HX receivers send when they lost a frame and need a fresh keyframe.
inline bool isKeyframeRequest(const std::string& xml) {
    return xml.find("<OMTHX Keyframe=\"true\"") != std::string::npos;
}

/**
 * Builds this frame's trailing metadata and accounts for it in the header. The metadata
 * travels after the payload, inside dataLength, with its null terminator (libomtnet's layout).
 * @return the metadata; send size() + 1 bytes of c_str()
 */
inline std::string attachSeq(FrameHeader& header, uint64_t seq) {
    std::string meta = "<OMTHX Seq=\"" + std::to_string(seq) + "\" />";
    header.metadataLength = static_cast<uint16_t>(meta.size() + 1);
    header.dataLength += header.metadataLength;
    return meta;
}

} // namespace omt

#endif // OMT_HX_METADATA_H