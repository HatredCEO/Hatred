#version 150

uniform sampler2D Sampler0;
uniform vec2 Resolution;
uniform vec4 GlowData;

in vec2 texCoord;
out vec4 fragColor;

const int DIRECTIONS = 16;
const int RINGS = 6;
const float TAU = 6.28318530718;

float maskSample(vec2 uv, out vec3 sampleColor) {
	if (uv.x <= 0.0 || uv.y <= 0.0 || uv.x >= 1.0 || uv.y >= 1.0) {
		sampleColor = vec3(0.0);
		return 0.0;
	}
	vec4 tex = texture(Sampler0, uv);
	sampleColor = tex.rgb;
	return tex.a;
}

void main() {
	vec2 pixel = 1.0 / max(Resolution, vec2(1.0));
	vec3 centerColor;
	float center = maskSample(texCoord, centerColor);
	float lineRadius = max(0.75, GlowData.x);
	float glowRadius = max(lineRadius, GlowData.y);

	float nearMask = 0.0;
	float halo = 0.0;
	float haloWeight = 0.0;
	vec3 accColor = vec3(0.0);
	float colorWeight = 0.0;

	for (int ring = 1; ring <= RINGS; ring++) {
		float progress = float(ring) / float(RINGS);
		float radius = mix(lineRadius, glowRadius, progress);
		float weight = pow(1.0 - progress * 0.82, 1.65);
		for (int direction = 0; direction < DIRECTIONS; direction++) {
			float angle = float(direction) / float(DIRECTIONS) * TAU;
			vec2 offset = vec2(cos(angle), sin(angle)) * pixel * radius;
			vec3 col;
			float sampleValue = maskSample(texCoord + offset, col);
			halo += sampleValue * weight;
			haloWeight += weight;
			if (sampleValue > 0.01) {
				accColor += col * weight * sampleValue;
				colorWeight += weight * sampleValue;
			}
		}
	}

	vec3 nearColor = vec3(0.0);
	float nearColorWeight = 0.0;
	for (int direction = 0; direction < DIRECTIONS; direction++) {
		float angle = float(direction) / float(DIRECTIONS) * TAU;
		vec2 offset = vec2(cos(angle), sin(angle)) * pixel * lineRadius;
		vec3 col;
		float sampleVal = maskSample(texCoord + offset, col);
		if (sampleVal > nearMask) {
			nearMask = sampleVal;
		}
		if (sampleVal > 0.01) {
			nearColor += col;
			nearColorWeight += 1.0;
		}
	}

	float outside = 1.0 - smoothstep(0.02, 0.32, center);
	float line = smoothstep(0.10, 0.72, nearMask) * outside;
	float glow = smoothstep(0.015, 0.34, halo / max(haloWeight, 0.001)) * outside;
	glow *= GlowData.z;

	float alpha = clamp((line * 0.92 + glow * 0.58) * GlowData.w, 0.0, 0.94);
	if (alpha <= 0.002) {
		discard;
	}

	vec3 bestColor = vec3(1.0);
	if (nearColorWeight > 0.0) {
		bestColor = nearColor / nearColorWeight;
	} else if (colorWeight > 0.0) {
		bestColor = accColor / max(colorWeight, 0.001);
	}

	vec3 core = mix(bestColor, vec3(1.0), line * 0.28);
	vec3 color = core * (0.72 + line * 0.48 + glow * 0.30);
	fragColor = vec4(color, alpha);
}
