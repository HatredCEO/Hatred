#version 150

uniform sampler2D Sampler0; // Pure scene color BEFORE hand/item
uniform sampler2D Sampler1; // Current depth WITH hand/item
uniform sampler2D Sampler2; // Scene depth BEFORE hand/item
uniform vec4 TintColor;
uniform float Time;
uniform vec2 Resolution;
uniform vec4 GlassParams; // x: Refraction, y: Liquid Speed, z: Gloss/Specular, w: Opacity

in vec2 TexCoord;
out vec4 OutColor;

float depthMask(vec2 uv) {
    float now = texture(Sampler1, uv).r;
    float was = texture(Sampler2, uv).r;
    return smoothstep(0.0001, 0.0005, was - now);
}

// Shadertoy 3cdXDX liquid glass distortion equation
vec2 getLiquidDistortion(vec2 uv, float t) {
    vec2 p = uv * 7.5;
    
    for (float i = 1.0; i < 7.0; i += 1.0) {
        p.x += (0.38 / i) * sin(i * 1.6 * p.y + t * 1.7);
        p.y += (0.38 / i) * cos(i * 1.4 * p.x - t * 1.5);
    }
    
    float wave1 = sin(p.x * 2.2 + p.y * 1.7 + t * 2.0);
    float wave2 = cos(p.y * 2.6 - p.x * 1.3 + t * 1.6);
    
    return vec2(wave1, wave2) * 0.04;
}

vec3 getGlassNormal(vec2 uv, float t, vec2 px) {
    vec2 center = getLiquidDistortion(uv, t);
    vec2 right  = getLiquidDistortion(uv + vec2(px.x * 2.0, 0.0), t);
    vec2 up     = getLiquidDistortion(uv + vec2(0.0, px.y * 2.0), t);
    
    float dX = (length(right) - length(center)) * 35.0;
    float dY = (length(up) - length(center)) * 35.0;
    
    return normalize(vec3(-dX, -dY, 1.0));
}

void main() {
    vec2 uv = TexCoord;
    float mask = depthMask(uv);

    if (mask < 0.01) discard;

    float t = Time * GlassParams.y;
    vec2 px = vec2(1.0 / max(Resolution.x, 1.0), 1.0 / max(Resolution.y, 1.0));

    // Dynamic liquid distortion field
    vec2 dist = getLiquidDistortion(uv, t) * GlassParams.x;

    // Chromatic dispersion (refractive index split on background scene)
    float disp = 0.008 * GlassParams.x;
    vec2 uvR = clamp(uv + dist * (1.0 + disp), 0.0, 1.0);
    vec2 uvG = clamp(uv + dist, 0.0, 1.0);
    vec2 uvB = clamp(uv + dist * (1.0 - disp), 0.0, 1.0);

    float sR = texture(Sampler0, uvR).r;
    float sG = texture(Sampler0, uvG).g;
    float sB = texture(Sampler0, uvB).b;
    vec3 sceneRefract = vec3(sR, sG, sB);

    // Liquid surface normal & 3D lighting
    vec3 normal = getGlassNormal(uv, t, px);
    vec3 lightDir = normalize(vec3(0.55, 0.85, 0.65));
    vec3 viewDir = vec3(0.0, 0.0, 1.0);

    // Specular gloss & caustics
    vec3 halfVec = normalize(lightDir + viewDir);
    float NdotH = max(dot(normal, halfVec), 0.0);
    float specGloss = pow(NdotH, 36.0) * GlassParams.z * 1.4;
    float specGlitter = pow(NdotH, 128.0) * GlassParams.z * 2.0;

    // Fresnel edge reflections
    float NdotV = max(dot(normal, viewDir), 0.0);
    float fresnel = pow(1.0 - NdotV, 3.5);

    // Fluid internal waves & caustics
    float caust = pow(clamp(sin((uv.x + dist.x) * 45.0 + t * 2.8) *
                            cos((uv.y + dist.y) * 45.0 - t * 2.2), 0.0, 1.0), 3.5);

    // Color grading & glass tint
    vec3 glassColor = mix(sceneRefract, TintColor.rgb, 0.24);
    glassColor += (specGloss + specGlitter) * vec3(1.0);
    glassColor += (fresnel * 0.85 + caust * 0.45) * TintColor.rgb;

    // Hand silhouette edge rim
    float edge = 0.0;
    for (int i = 0; i < 4; i++) {
        vec2 dir = vec2(cos(float(i) * 1.5707), sin(float(i) * 1.5707)) * px * 2.5;
        edge += abs(mask - depthMask(uv + dir));
    }
    edge = clamp(edge * 0.6, 0.0, 1.0);
    glassColor += (TintColor.rgb * 0.9 + vec3(0.35)) * edge * 0.9;

    // Output opaque/semi-translucent glass replacing the item
    float alpha = mask * clamp(GlassParams.w, 0.0, 1.0);
    if (alpha <= 0.001) discard;

    OutColor = vec4(glassColor, alpha);
}
