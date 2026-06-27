const SHARE_TITLE = '可测绿牌资格、居住证积分、留学生落户、居转户、人才引进落户';
const SHARE_IMAGE_URL = '/static/home-shanghai-skyline.jpg';
const SHARE_PATH = '/pages/home/index';

export function getShareAppMessage() {
  return {
    title: SHARE_TITLE,
    path: SHARE_PATH,
    imageUrl: SHARE_IMAGE_URL
  };
}

export function getShareTimelineMessage() {
  return {
    title: SHARE_TITLE,
    query: 'from=timeline-share',
    imageUrl: SHARE_IMAGE_URL
  };
}
